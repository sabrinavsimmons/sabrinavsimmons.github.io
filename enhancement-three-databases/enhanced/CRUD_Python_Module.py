# AnimalShelter CRUD module for the Austin Animal Center dataset
# Wraps MongoDB Create/Read/Update/Delete operations for the Grazioso
# Salvare dashboard (originally CS-340 Project Two).
#
# CS-499 Enhancement Three (Databases):
#   1. Credentials and connection settings are read from environment
#      variables (or a private settings file) instead of being hardcoded,
#      and the username and password are URL-escaped before use.
#   2. Every query, sort field, and document is checked against an
#      allow-list before it reaches MongoDB. This blocks NoSQL operator
#      injection (for example {"$where": ...}) and stops an empty or
#      malformed filter from updating or deleting every record.
#   3. Aggregation pipelines run on the database server, through an
#      allow-listed aggregate() method and a breed_counts() helper used by
#      the dashboard's pie chart.
#   4. The rescue filter definitions live here, in one place, so the
#      dashboard and any future tool use the same criteria.
#
# Database-side changes made in the same enhancement (see narrative):
#   - Compound index rescue_filter_idx on
#     {animal_type, sex_upon_outcome, breed, age_upon_outcome_in_weeks}
#   - $jsonSchema validator on the animals collection
#   - Access control enabled, with a read-only role for the dashboard

import os
from typing import Optional
from urllib.parse import quote_plus

from pymongo import MongoClient


# ---------------------------------------------------------------------------
# Allow-lists
# ---------------------------------------------------------------------------

# Every field that exists in the animals collection. Queries, sorts, and
# documents may only use these names.
ALLOWED_FIELDS = frozenset({
    "_id", "rec_num", "age_upon_outcome", "animal_id", "animal_type",
    "breed", "color", "date_of_birth", "datetime", "monthyear", "name",
    "outcome_subtype", "outcome_type", "sex_upon_outcome",
    "location_lat", "location_long", "age_upon_outcome_in_weeks",
})

# Query operators the application is allowed to use. Operators that run
# code or can be abused ($where, $function, $expr, $accumulator) are not
# on this list, so they are rejected.
ALLOWED_QUERY_OPERATORS = frozenset({
    "$eq", "$ne", "$gt", "$gte", "$lt", "$lte", "$in", "$nin",
    "$and", "$or", "$exists",
})

# Aggregation stages the application is allowed to use. Stages that write
# data ($out, $merge) or reach into other collections ($lookup) are not on
# this list, so a pipeline cannot be used to copy or overwrite data.
ALLOWED_PIPELINE_STAGES = frozenset({
    "$match", "$group", "$sort", "$limit", "$project", "$count", "$unwind",
})

# Rescue filters from the Grazioso Salvare specification. Defined once here
# so the dashboard and the database index use the same criteria.
RESCUE_FILTERS = {
    "water": {
        "animal_type": "Dog",
        "breed": {"$in": ["Labrador Retriever Mix", "Chesapeake Bay Retriever",
                          "Newfoundland"]},
        "sex_upon_outcome": "Intact Female",
        "age_upon_outcome_in_weeks": {"$gte": 26, "$lte": 156},
    },
    "mountain": {
        "animal_type": "Dog",
        "breed": {"$in": ["German Shepherd", "Alaskan Malamute",
                          "Old English Sheepdog", "Siberian Husky",
                          "Rottweiler"]},
        "sex_upon_outcome": "Intact Male",
        "age_upon_outcome_in_weeks": {"$gte": 26, "$lte": 156},
    },
    "disaster": {
        "animal_type": "Dog",
        "breed": {"$in": ["Doberman Pinscher", "German Shepherd",
                          "Golden Retriever", "Bloodhound", "Rottweiler"]},
        "sex_upon_outcome": "Intact Male",
        "age_upon_outcome_in_weeks": {"$gte": 20, "$lte": 300},
    },
}

# Default location of the private settings file. It lives in the home
# folder, outside the project workspace, so it is never zipped, committed,
# or published with the code.
DEFAULT_SETTINGS_FILE = os.path.join(os.path.expanduser("~"), ".aac.env")


class QueryValidationError(ValueError):
    """Raised when a query, sort, document, or pipeline fails validation."""


def rescue_query(rescue_type: Optional[str]) -> dict:
    """Return a copy of the query for a rescue type, or {} for all animals."""
    if rescue_type in RESCUE_FILTERS:
        # Return a copy so callers cannot change the shared definition
        return {key: (dict(value) if isinstance(value, dict) else value)
                for key, value in RESCUE_FILTERS[rescue_type].items()}
    return {}


def load_settings_file(path: str = DEFAULT_SETTINGS_FILE) -> None:
    """Load KEY=VALUE lines from a private settings file into os.environ.

    Values that are already set in the environment are not overwritten,
    so a real environment variable always wins over the file.
    """
    if not os.path.isfile(path):
        return
    with open(path, "r", encoding="utf-8") as settings:
        for line in settings:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            os.environ.setdefault(key.strip(), value.strip())


class AnimalShelter(object):
    """ CRUD operations for Animal collection in MongoDB """

    def __init__(
        self,
        username: Optional[str] = None,
        password: Optional[str] = None,
        settings_file: str = DEFAULT_SETTINGS_FILE,
    ) -> None:
        # Connection settings come from environment variables, which may be
        # filled from the private settings file. Passing a username and
        # password directly is still supported for testing.
        load_settings_file(settings_file)

        user = username or os.environ.get("AAC_USER")
        pwd = password or os.environ.get("AAC_PASS")
        host = os.environ.get("AAC_HOST", "localhost")
        port = int(os.environ.get("AAC_PORT", "27017"))
        db_name = os.environ.get("AAC_DB", "aac")
        col_name = os.environ.get("AAC_COL", "animals")
        auth_db = os.environ.get("AAC_AUTH_DB", "admin")

        if not user or not pwd:
            # Do not echo any part of the credentials back to the user
            raise ValueError(
                "Database credentials are missing. Set AAC_USER and AAC_PASS "
                "in the environment or in the settings file."
            )

        # quote_plus escapes characters such as @, :, and / so a strong
        # password cannot break the connection string
        uri = "mongodb://%s:%s@%s:%d/?authSource=%s" % (
            quote_plus(user), quote_plus(pwd), host, port, quote_plus(auth_db))

        self.client = MongoClient(uri, serverSelectionTimeoutMS=5000)
        self.database = self.client[db_name]
        self.collection = self.database[col_name]

        # Force authentication now, so a bad login fails here instead of
        # being silently caught inside read(), create(), and so on
        self.client.admin.command("ping")

    # -----------------------------------------------------------------------
    # Validation helpers
    # -----------------------------------------------------------------------

    # Validates that a dictionary has actual usable content, not just non-None.
    # Rejects None, non-dict input, empty dicts, and dicts whose values
    # are all None, empty strings, or whitespace-only strings.
    @staticmethod
    def _has_valid_data(candidate: Optional[dict]) -> bool:
        if candidate is None:
            return False
        if not isinstance(candidate, dict):
            return False
        if len(candidate) == 0:
            return False
        for value in candidate.values():
            if isinstance(value, str):
                if value.strip() != "":
                    return True
            else:
                if value is not None:
                    return True
        return False

    @staticmethod
    def _validate_query(query, depth: int = 0) -> None:
        """Check a filter against the field and operator allow-lists.

        Walks the whole filter, including nested $and / $or lists, and
        raises QueryValidationError on the first problem it finds.
        """
        if depth > 10:
            raise QueryValidationError("Query is nested too deeply")
        if not isinstance(query, dict):
            raise QueryValidationError("Query must be a dictionary")

        for key, value in query.items():
            if not isinstance(key, str):
                raise QueryValidationError("Query keys must be strings")

            if key.startswith("$"):
                # Only the logical operators may appear at this level
                if key not in ("$and", "$or"):
                    raise QueryValidationError("Operator not allowed: %s" % key)
                if not isinstance(value, list) or len(value) == 0:
                    raise QueryValidationError("%s needs a non-empty list" % key)
                for clause in value:
                    AnimalShelter._validate_query(clause, depth + 1)
                continue

            if key not in ALLOWED_FIELDS:
                raise QueryValidationError("Field not allowed: %s" % key)

            # A field may be compared to a plain value or to an operator dict
            if isinstance(value, dict):
                if len(value) == 0:
                    raise QueryValidationError("Empty condition for %s" % key)
                for op, operand in value.items():
                    if op not in ALLOWED_QUERY_OPERATORS or op in ("$and", "$or"):
                        raise QueryValidationError("Operator not allowed: %s" % op)
                    if op in ("$in", "$nin") and not isinstance(operand, list):
                        raise QueryValidationError("%s needs a list" % op)
                    if isinstance(operand, dict):
                        raise QueryValidationError("Nested objects are not allowed")

    @staticmethod
    def _validate_document(data: dict) -> None:
        """Check that a document only uses known fields and plain keys."""
        if not isinstance(data, dict):
            raise QueryValidationError("Document must be a dictionary")
        for key, value in data.items():
            if not isinstance(key, str) or key.startswith("$") or "." in key:
                raise QueryValidationError("Invalid field name: %s" % key)
            if key not in ALLOWED_FIELDS or key == "_id":
                raise QueryValidationError("Field not allowed: %s" % key)
            if isinstance(value, dict):
                raise QueryValidationError("Nested objects are not allowed")

    @staticmethod
    def _validate_pipeline(pipeline) -> None:
        """Check an aggregation pipeline against the stage allow-list."""
        if not isinstance(pipeline, list) or len(pipeline) == 0:
            raise QueryValidationError("Pipeline must be a non-empty list")
        for stage in pipeline:
            if not isinstance(stage, dict) or len(stage) != 1:
                raise QueryValidationError("Each stage must have one operator")
            name = next(iter(stage))
            if name not in ALLOWED_PIPELINE_STAGES:
                raise QueryValidationError("Stage not allowed: %s" % name)
            if name == "$match":
                AnimalShelter._validate_query(stage[name])

    # -----------------------------------------------------------------------
    # CRUD methods
    # -----------------------------------------------------------------------

    # Create method to implement the C in CRUD.
    def create(self, data: dict) -> bool:
        if not self._has_valid_data(data):
            raise Exception("Nothing to save, because data parameter is empty")
        self._validate_document(data)
        try:
            result = self.collection.insert_one(data)
            # result.acknowledged is True if MongoDB confirmed the write
            return result.acknowledged
        except Exception:
            # Do not expose the raw exception message; it can reveal
            # internal details that could help an attacker
            print("An error occurred while accessing the database.")
            return False

    # Create method to implement the R in CRUD.
    # An empty dict {} is a valid MongoDB query meaning "match everything",
    # so read() accepts it. Every other query is checked by the allow-list.
    def read(
        self,
        query: dict,
        sort_by: Optional[str] = None,
        sort_order: int = 1,
        limit: int = 0,
        projection: Optional[dict] = None,
    ) -> list:
        if query is None or not isinstance(query, dict):
            raise Exception("Query parameter must be a dictionary")
        self._validate_query(query)
        if sort_by is not None and sort_by not in ALLOWED_FIELDS:
            raise QueryValidationError("Sort field not allowed: %s" % sort_by)
        if sort_order not in (1, -1):
            raise QueryValidationError("sort_order must be 1 or -1")
        if not isinstance(limit, int) or isinstance(limit, bool) or limit < 0:
            raise QueryValidationError("limit must be a whole number, 0 or more")
        if projection is not None:
            if not isinstance(projection, dict) or any(
                    k not in ALLOWED_FIELDS or v not in (0, 1, True, False)
                    for k, v in projection.items()):
                raise QueryValidationError("Projection not allowed")
        try:
            cursor = self.collection.find(query, projection)
            if sort_by is not None:
                cursor = cursor.sort(sort_by, sort_order)
            if limit > 0:
                cursor = cursor.limit(limit)
            # converting the cursor to a list materializes the results
            return list(cursor)
        except Exception:
            print("An error occurred while accessing the database.")
            return []

    # Create method to implement the U in CRUD.
    def update(self, query: dict, update_data: dict) -> int:
        # An empty filter would match every record, so update() requires a
        # real filter. This guards against changing the whole collection.
        if not (self._has_valid_data(query) and self._has_valid_data(update_data)):
            raise Exception("Query and update data parameters cannot be empty")
        self._validate_query(query)
        self._validate_document(update_data)
        try:
            result = self.collection.update_many(query, {"$set": update_data})
            # modified_count reflects documents actually changed
            return result.modified_count
        except Exception:
            print("An error occurred while accessing the database.")
            return 0

    # Create method to implement the D in CRUD.
    def delete(self, query: dict) -> int:
        # Same guard as update(): an empty filter would delete everything
        if not self._has_valid_data(query):
            raise Exception("Query parameter cannot be empty")
        self._validate_query(query)
        try:
            result = self.collection.delete_many(query)
            # deleted_count reflects the number of documents removed
            return result.deleted_count
        except Exception:
            print("An error occurred while accessing the database.")
            return 0

    # -----------------------------------------------------------------------
    # Aggregation
    # -----------------------------------------------------------------------

    def aggregate(self, pipeline: list) -> list:
        """Run an allow-listed aggregation pipeline on the server."""
        self._validate_pipeline(pipeline)
        try:
            return list(self.collection.aggregate(pipeline))
        except Exception:
            print("An error occurred while accessing the database.")
            return []

    def breed_counts(self, query: Optional[dict] = None, top_n: int = 10) -> list:
        """Count animals by breed on the server and group the rest as Other.

        Returns a list of {"breed": ..., "count": ...} dictionaries, largest
        first, with at most top_n named breeds plus one "Other" entry.
        Counting on the server means only a few small rows travel to the
        dashboard instead of every matching record.
        """
        if not isinstance(top_n, int) or top_n < 1:
            raise QueryValidationError("top_n must be a positive whole number")
        pipeline = [
            {"$match": query or {}},
            {"$group": {"_id": "$breed", "count": {"$sum": 1}}},
            {"$sort": {"count": -1, "_id": 1}},
        ]
        rows = self.aggregate(pipeline)
        result = [{"breed": r["_id"], "count": r["count"]} for r in rows[:top_n]]
        other = sum(r["count"] for r in rows[top_n:])
        if other > 0:
            result.append({"breed": "Other", "count": other})
        return result
