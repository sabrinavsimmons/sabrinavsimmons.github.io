// CS-499 Enhancement Three (Databases): MongoDB changes
// Grazioso Salvare Dashboard, aac.animals collection
// Sabrina Simmons
//
// These are the database-side changes made with mongosh in Codio. They are
// saved here so the work can be reviewed and repeated. Run while access
// control is still off, or as an account with the needed privileges:
//     mongosh database_enhancements.js
// Passwords are typed at a hidden prompt and are never stored in this file.

const aac = db.getSiblingDB("aac");
const admin = db.getSiblingDB("admin");

// ---------------------------------------------------------------------------
// 1. Compound index for the rescue filters
// ---------------------------------------------------------------------------
// Field order follows the Equality, Sort, Range guideline: exact matches
// first, then the breed list, then the age range.
// Measured with explain("executionStats"), documents examined:
//     Water     608 -> 17
//     Mountain   47 ->  5
//     Disaster   36 ->  4
aac.animals.createIndex(
  { animal_type: 1, sex_upon_outcome: 1, breed: 1, age_upon_outcome_in_weeks: 1 },
  { name: "rescue_filter_idx" }
);

// ---------------------------------------------------------------------------
// 2. JSON Schema validation
// ---------------------------------------------------------------------------
// Findings from profiling the data before writing the rules:
//   - name holds 9,982 strings and 18 integers, so both types are allowed
//   - age_upon_outcome_in_weeks holds 9,964 doubles and 36 integers
//   - one record has a negative age (-7.04 weeks), which is impossible
// validationLevel "moderate" checks every new record and every edit to a
// valid record, but leaves the one existing bad record unchanged so the
// data owner can correct it with the right dates.
aac.runCommand({
  collMod: "animals",
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["animal_id", "animal_type", "breed", "sex_upon_outcome",
                 "age_upon_outcome_in_weeks", "outcome_type"],
      properties: {
        animal_id: { bsonType: "string", minLength: 1 },
        animal_type: { enum: ["Bird", "Cat", "Dog", "Livestock", "Other"] },
        breed: { bsonType: "string", minLength: 1 },
        name: { bsonType: ["string", "int"] },
        sex_upon_outcome: { enum: ["Intact Female", "Intact Male",
                                   "Neutered Male", "Spayed Female", "Unknown"] },
        age_upon_outcome_in_weeks: { bsonType: ["double", "int"], minimum: 0 },
        outcome_type: { bsonType: "string" },
        location_lat: { bsonType: "double", minimum: -90, maximum: 90 },
        location_long: { bsonType: "double", minimum: -180, maximum: 180 },
        rec_num: { bsonType: "int" }
      }
    }
  },
  validationLevel: "moderate",
  validationAction: "error"
});

// ---------------------------------------------------------------------------
// 3. Least-privilege accounts
// ---------------------------------------------------------------------------
//   aacadmin  - manages users only
//   aacuser   - readWrite on aac (existing account, used for maintenance)
//   aacreader - custom role that can only run find on aac.animals,
//               used by the dashboard
admin.createUser({
  user: "aacadmin",
  pwd: passwordPrompt(),
  roles: [{ role: "userAdminAnyDatabase", db: "admin" }]
});

admin.createRole({
  role: "dashboardReadOnly",
  privileges: [{ resource: { db: "aac", collection: "animals" }, actions: ["find"] }],
  roles: []
});

admin.createUser({
  user: "aacreader",
  pwd: passwordPrompt(),
  roles: [{ role: "dashboardReadOnly", db: "admin" }]
});

// ---------------------------------------------------------------------------
// 4. Access control (done in the terminal, not in mongosh)
// ---------------------------------------------------------------------------
// Before: the server warned "Access control is not enabled for the
// database. Read and write access to data and configuration is
// unrestricted." Anyone on the machine could read or delete every record.
//
//   sudo cp /etc/mongod.conf /etc/mongod.conf.bak
//   sudo sed -i 's/^#security:/security:\n  authorization: enabled/' /etc/mongod.conf
//   sudo service mongod restart
//
// Verified after the restart:
//   no login               -> "Command aggregate requires authentication"
//   aacreader count        -> 10000
//   aacreader deleteOne    -> "not authorized on aac to execute command"
//
// bindIp: 127.0.0.1 was already set, so the server only accepts local
// connections.
//
// The dashboard reads its credentials from ~/.aac.env (permissions 600),
// which lives outside the project folder:
//   AAC_USER=aacreader
//   AAC_PASS=<private>
