# AnimalShelter CRUD module for the Austin Animal Center dataset
# Wraps MongoDB Create/Read/Update/Delete operations for Project Two / CS-340

from pymongo import MongoClient 
from bson.objectid import ObjectId 
from typing import Optional

class AnimalShelter(object): 
    """ CRUD operations for Animal collection in MongoDB """ 

    def __init__(self, username: str, password: str) -> None:
        # Initializing the MongoClient. This helps to access the MongoDB 
        # databases and collections. This is hard-wired to use the aac 
        # database, the animals collection, and the aac user. 
        # 
        # You must edit the password below for your environment. 
        # 
        # Connection Variables 
        # 
        USER = username 
        PASS = password
        HOST = 'localhost'
        PORT = 27017
        DB = 'aac'
        COL = 'animals' 
        # 
        # Initialize Connection 
        # 
        self.client = MongoClient('mongodb://%s:%s@%s:%d' % (USER,PASS,HOST,PORT)) 
        self.database = self.client['%s' % (DB)] 
        self.collection = self.database['%s' % (COL)]

        # Force authentication to happen now, rather than waiting for the
        # first CRUD operation. This way, if the username/password are
        # wrong, the error surfaces here in __init__ instead of being
        # silently caught inside read()/create()/etc.
        self.client.admin.command('ping')

    # Validates that a dictionary has actual usable content, not just non-None.
    # Rejects None, non-dict input, empty dicts, and dicts whose values
    # are all None, empty strings, or whitespace-only strings.
    def _has_valid_data(self, candidate: Optional[dict]) -> bool:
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

    # Complete this create method to implement the C in CRUD. 
    def create(self, data: dict) -> bool:
        if self._has_valid_data(data):
            try:
                result = self.collection.insert_one(data)
                # result.acknowledged is True if MongoDB confirmed the write
                return result.acknowledged
            except Exception:
                # Don't expose the raw exception message to the console/user;
                # it can reveal internal details (connection info, field
                # names, query structure) that could help an attacker
                print("An error occurred while accessing the database.")
                return False
        else:
            raise Exception("Nothing to save, because data parameter is empty") 

    # Create method to implement the R in CRUD.
    # An empty dict {} is a valid MongoDB query meaning "match everything"
    # it must NOT be rejected the way empty/missing data is rejected for
    # create/update/delete. Only reject None or a non-dict.
    def read(
        self,
        query: dict,
        sort_by: Optional[str] = None,
        sort_order: int = 1,
        limit: int = 0
    ) -> list:
        # sort_by: optional field name to sort results by (e.g. "name",
        #          "age_upon_outcome_in_weeks"). Omit to use the database's
        #          natural order.
        # sort_order: 1 for ascending, -1 for descending.
        # limit: maximum number of documents to return. 0 means no limit,
        #        matching PyMongo's own find() behavior.
        if query is None or not isinstance(query, dict):
            raise Exception("Query parameter must be a dictionary")
        try:
            cursor = self.collection.find(query)
            # find() returns a cursor, not the documents themselves
            if sort_by is not None:
                cursor = cursor.sort(sort_by, sort_order)
            if limit > 0:
                cursor = cursor.limit(limit)
            # converting it to a list materializes the actual results
            return list(cursor)
        except Exception:
            # Don't expose the raw exception message to the console/user;
            # it can reveal internal details (connection info, field
            # names, query structure) that could help an attacker
            print("An error occurred while accessing the database.")
            return []

    # Create method to implement the U in CRUD.
    def update(self, query: dict, update_data: dict) -> int:
        if self._has_valid_data(query) and self._has_valid_data(update_data):
            try:
                result = self.collection.update_many(query, {"$set": update_data})
                # modified_count reflects documents actually changed,
                # not just documents matched
                return result.modified_count
            except Exception:
                # Don't expose the raw exception message to the console/user;
                # it can reveal internal details (connection info, field
                # names, query structure) that could help an attacker
                print("An error occurred while accessing the database.")
                return 0
        else:
            raise Exception("Query and update data parameters cannot be empty")

    # Create method to implement the D in CRUD.
    def delete(self, query: dict) -> int:
        if self._has_valid_data(query):
            try:
                result = self.collection.delete_many(query)
                # deleted_count reflects the number of documents removed
                return result.deleted_count
            except Exception:
                # Don't expose the raw exception message to the console/user;
                # it can reveal internal details (connection info, field
                # names, query structure) that could help an attacker
                print("An error occurred while accessing the database.")
                return 0
        else:
            raise Exception("Query parameter cannot be empty")