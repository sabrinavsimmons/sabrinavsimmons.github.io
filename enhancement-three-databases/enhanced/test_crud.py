# Tests for the enhanced AnimalShelter CRUD module (CS-499 Enhancement Three)
#
# Part 1 (always runs): validation tests. These check the allow-lists
#   without touching the database.
# Part 2 (runs when the database is reachable): live tests against MongoDB
#   in Codio, using the read-only dashboard account from ~/.aac.env.
# Part 3 (runs when write credentials are given): live create, update, and
#   delete tests with the read-write account. The password is typed at a
#   hidden prompt and is never stored.
#
# Run from the terminal:  python3 test_crud.py

import getpass
import os
import sys
import unittest

from CRUD_Python_Module import (
    AnimalShelter, QueryValidationError, RESCUE_FILTERS, rescue_query,
)

V = AnimalShelter  # shorter name for the static validators


class ValidationTests(unittest.TestCase):
    """Part 1: allow-list checks, no database needed."""

    def test_rescue_filters_pass_validation(self):
        for name in RESCUE_FILTERS:
            V._validate_query(rescue_query(name))

    def test_empty_query_allowed_for_read(self):
        V._validate_query({})

    def test_where_operator_blocked(self):
        with self.assertRaises(QueryValidationError):
            V._validate_query({"$where": "sleep(5000)"})

    def test_operator_injected_into_field_blocked(self):
        # Classic NoSQL injection: a login-style value replaced by an operator
        with self.assertRaises(QueryValidationError):
            V._validate_query({"name": {"$regex": ".*"}})

    def test_expr_operator_blocked(self):
        with self.assertRaises(QueryValidationError):
            V._validate_query({"$expr": {"$gt": ["$rec_num", 0]}})

    def test_unknown_field_blocked(self):
        with self.assertRaises(QueryValidationError):
            V._validate_query({"password": "x"})

    def test_nested_and_or_checked(self):
        V._validate_query({"$or": [{"breed": "Beagle"}, {"animal_type": "Cat"}]})
        with self.assertRaises(QueryValidationError):
            V._validate_query({"$or": [{"breed": "Beagle"}, {"$where": "1"}]})

    def test_in_requires_list(self):
        with self.assertRaises(QueryValidationError):
            V._validate_query({"breed": {"$in": "Beagle"}})

    def test_document_rejects_operator_keys(self):
        with self.assertRaises(QueryValidationError):
            V._validate_document({"$set": {"name": "x"}})

    def test_document_rejects_dotted_keys(self):
        with self.assertRaises(QueryValidationError):
            V._validate_document({"name.first": "x"})

    def test_document_rejects_unknown_field(self):
        with self.assertRaises(QueryValidationError):
            V._validate_document({"is_admin": True})

    def test_pipeline_blocks_out_and_merge(self):
        for stage in ({"$out": "stolen"}, {"$merge": {"into": "x"}},
                      {"$lookup": {"from": "users"}}):
            with self.assertRaises(QueryValidationError):
                V._validate_pipeline([{"$match": {}}, stage])

    def test_pipeline_match_is_validated(self):
        with self.assertRaises(QueryValidationError):
            V._validate_pipeline([{"$match": {"$where": "1"}}])

    def test_has_valid_data_rejects_empty(self):
        for bad in (None, {}, {"name": ""}, {"name": "   "}, {"name": None}, []):
            self.assertFalse(V._has_valid_data(bad))


def connect_read_only():
    """Connect with the dashboard account, or return None if unavailable."""
    try:
        return AnimalShelter()
    except Exception:
        return None


READER = connect_read_only()


@unittest.skipIf(READER is None, "Database not reachable with ~/.aac.env")
class LiveReadTests(unittest.TestCase):
    """Part 2: live reads with the read-only dashboard account."""

    def test_read_all(self):
        self.assertGreater(len(READER.read({}, limit=5)), 0)

    def test_rescue_counts(self):
        expected = {"water": 17, "mountain": 5, "disaster": 4}
        for name, count in expected.items():
            self.assertEqual(len(READER.read(rescue_query(name))), count)

    def test_read_rejects_injection(self):
        with self.assertRaises(QueryValidationError):
            READER.read({"$where": "1"})

    def test_read_rejects_bad_sort_field(self):
        with self.assertRaises(QueryValidationError):
            READER.read({}, sort_by="$natural")

    def test_breed_counts_matches_read(self):
        rows = READER.breed_counts(rescue_query("water"))
        self.assertEqual(sum(r["count"] for r in rows), 17)

    def test_breed_counts_groups_other(self):
        rows = READER.breed_counts({}, top_n=10)
        self.assertLessEqual(len(rows), 11)
        self.assertEqual(rows[-1]["breed"], "Other")
        self.assertEqual(sum(r["count"] for r in rows),
                         READER.collection.count_documents({}))

    def test_read_only_account_cannot_write(self):
        # The dashboard account has find permission only, so MongoDB
        # refuses the insert and create() reports failure
        self.assertFalse(READER.create({"animal_id": "RO-TEST",
                                        "animal_type": "Dog"}))


def connect_read_write():
    """Ask for the read-write account only when run in a terminal."""
    user = os.environ.get("AAC_RW_USER")
    if user is None and sys.stdin.isatty():
        user = input("Read-write username for Part 3 (Enter to skip): ").strip()
    if not user:
        return None
    pwd = os.environ.get("AAC_RW_PASS") or getpass.getpass("Password: ")
    try:
        return AnimalShelter(user, pwd)
    except Exception:
        print("Could not log in with the read-write account; Part 3 skipped.")
        return None


WRITER = None

TEST_ANIMAL = {
    "animal_id": "CS499-TEST",
    "animal_type": "Dog",
    "breed": "Test Breed",
    "name": "Tester",
    "sex_upon_outcome": "Unknown",
    "age_upon_outcome_in_weeks": 10.0,
    "outcome_type": "Adoption",
}


class LiveWriteTests(unittest.TestCase):
    """Part 3: live create, update, and delete with the read-write account."""

    def setUp(self):
        if WRITER is None:
            self.skipTest("No read-write credentials given")
        WRITER.collection.delete_many({"animal_id": "CS499-TEST"})

    def tearDown(self):
        if WRITER is not None:
            WRITER.collection.delete_many({"animal_id": "CS499-TEST"})

    def test_create_read_update_delete(self):
        self.assertTrue(WRITER.create(dict(TEST_ANIMAL)))
        self.assertEqual(len(WRITER.read({"animal_id": "CS499-TEST"})), 1)
        self.assertEqual(WRITER.update({"animal_id": "CS499-TEST"},
                                       {"name": "Updated"}), 1)
        self.assertEqual(WRITER.read({"animal_id": "CS499-TEST"})[0]["name"],
                         "Updated")
        self.assertEqual(WRITER.delete({"animal_id": "CS499-TEST"}), 1)

    def test_schema_validator_rejects_bad_record(self):
        bad = dict(TEST_ANIMAL, animal_type="Dragon",
                   age_upon_outcome_in_weeks=-1)
        self.assertFalse(WRITER.create(bad))
        self.assertEqual(len(WRITER.read({"animal_id": "CS499-TEST"})), 0)

    def test_empty_filter_cannot_delete_everything(self):
        with self.assertRaises(Exception):
            WRITER.delete({})
        with self.assertRaises(Exception):
            WRITER.update({}, {"name": "x"})


if __name__ == "__main__":
    WRITER = connect_read_write()
    unittest.main(verbosity=2)
