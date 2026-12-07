//============================================================================
// Name        : ProjectTwo.cpp
// Author      : Sabrina Simmons
// Course      : CS-300-14318-M01 DSA: Analysis and Design
// Description : ABCU advising assistance program. Loads course data from a
//               CSV file into a self-balancing binary search tree (std::map)
//               and lets advisors print a sorted course list or look up a
//               single course and its prerequisites.
//============================================================================

#include <cctype>
#include <fstream>
#include <iostream>
#include <map>
#include <set>
#include <string>
#include <vector>

using namespace std;

//============================================================================
// Course data
//============================================================================

/**
 * Holds the data from a single line of the course file.
 */
struct Course {
    string courseNumber;           // for example, CSCI200
    string title;                  // for example, Data Structures
    vector<string> prerequisites;  // zero or more course numbers
};

//============================================================================
// Input helpers
//============================================================================

/**
 * Remove leading and trailing whitespace from a string, including the
 * carriage return character left behind by Windows line endings.
 *
 * @param text The string to trim
 * @return The trimmed string
 */
string trim(const string& text) {
    const string whitespace = " \t\r\n";
    size_t start = text.find_first_not_of(whitespace);

    // The string is empty or contains only whitespace
    if (start == string::npos) {
        return "";
    }

    size_t end = text.find_last_not_of(whitespace);
    return text.substr(start, end - start + 1);
}

/**
 * Return an uppercase copy of a string. Course numbers are compared in
 * uppercase so that "csci400" and "CSCI400" refer to the same course.
 *
 * @param text The string to convert
 * @return The uppercase copy
 */
string toUpper(const string& text) {
    string result = text;
    for (char& c : result) {
        c = static_cast<char>(toupper(static_cast<unsigned char>(c)));
    }
    return result;
}

/**
 * Split one line of the CSV file into trimmed tokens. Empty tokens are kept
 * here so the caller can decide how to treat them; for example, the input
 * file ends some lines with empty fields like "MATH201,Discrete Mathematics,,".
 *
 * @param line The line to split
 * @return The list of trimmed tokens
 */
vector<string> splitLine(const string& line) {
    vector<string> tokens;
    string token;

    for (char c : line) {
        if (c == ',') {
            tokens.push_back(trim(token));
            token.clear();
        }
        else {
            token += c;
        }
    }

    // The last token has no comma after it
    tokens.push_back(trim(token));
    return tokens;
}

/**
 * Convert the user's menu input into an integer choice. The whole input
 * must be a number, so entries like "abc" or "2x" are rejected instead of
 * being partially read.
 *
 * @param input The raw text the user typed
 * @param choice Set to the parsed number when the input is valid
 * @return True if the input was a valid whole number
 */
bool parseMenuChoice(const string& input, int& choice) {
    string cleaned = trim(input);

    if (cleaned.empty()) {
        return false;
    }

    try {
        size_t charsRead = 0;
        choice = stoi(cleaned, &charsRead);

        // Reject input with extra characters after the number, such as "2x"
        return charsRead == cleaned.size();
    }
    catch (...) {
        // stoi throws if the input is not a number or is out of range
        return false;
    }
}

//============================================================================
// Loading the data structure
//============================================================================

/**
 * Open the course file, validate every line, and load the courses into the
 * data structure. Validation uses two passes, because a prerequisite can
 * appear on a later line than the course that lists it:
 *   Pass 1 reads every line, checks that it has at least a course number and
 *          a title, and records every valid course number.
 *   Pass 2 checks that each prerequisite exists as a course in the file,
 *          then creates the Course object and inserts it.
 *
 * Courses are loaded into a temporary map first, so a missing or unreadable
 * file leaves any previously loaded data untouched.
 *
 * @param fileName The name of the CSV file to load
 * @param courses The data structure to fill, keyed by course number
 * @return True if the file was opened and at least one course was loaded
 */
bool loadCourses(const string& fileName, map<string, Course>& courses) {
    ifstream file(fileName);

    if (!file.is_open()) {
        cout << "Error: could not open file \"" << fileName << "\"." << endl;
        return false;
    }

    vector<vector<string>> parsedLines;

    // std::set is a balanced tree, so each lookup is O(log n) even in the
    // worst case, instead of the O(n) scan a vector would require
    set<string> validCourseNumbers;

    string line;
    int lineNumber = 0;

    // ---------- Pass 1: read and check the basic format of every line ----------
    while (getline(file, line)) {
        lineNumber++;

        // Some editors add a hidden byte-order mark to the start of a file;
        // remove it so the first course number is read correctly
        if (lineNumber == 1 && line.size() >= 3 &&
            line.compare(0, 3, "\xEF\xBB\xBF") == 0) {
            line = line.substr(3);
        }

        // Skip blank lines rather than treating them as errors
        if (trim(line).empty()) {
            continue;
        }

        vector<string> tokens = splitLine(line);

        // Validation A: every line needs a course number and a title
        if (tokens.size() < 2 || tokens[0].empty() || tokens[1].empty()) {
            cout << "Error on line " << lineNumber
                << ": a course must have a course number and a title." << endl;
            continue;
        }

        tokens[0] = toUpper(tokens[0]);

        // A course number listed twice would overwrite the first entry
        if (validCourseNumbers.count(tokens[0]) > 0) {
            cout << "Error on line " << lineNumber << ": course "
                << tokens[0] << " is listed more than once." << endl;
            continue;
        }

        validCourseNumbers.insert(tokens[0]);
        parsedLines.push_back(tokens);
    }

    file.close();

    // ---------- Pass 2: validate prerequisites and create Course objects ----------
    map<string, Course> loadedCourses;

    for (const vector<string>& tokens : parsedLines) {
        Course course;
        course.courseNumber = tokens[0];
        course.title = tokens[1];

        // Every token after the title is a prerequisite course number
        for (size_t i = 2; i < tokens.size(); i++) {
            string prereqNumber = toUpper(tokens[i]);

            // Empty fields, such as the trailing commas in the input file,
            // mean "no prerequisite here", not a missing course
            if (prereqNumber.empty()) {
                continue;
            }

            // Validation B: the prerequisite must exist as a course in the file
            if (validCourseNumbers.count(prereqNumber) == 0) {
                cout << "Error: prerequisite " << prereqNumber << " for course "
                    << course.courseNumber << " does not exist in the file." << endl;
                continue;
            }

            course.prerequisites.push_back(prereqNumber);
        }

        loadedCourses[course.courseNumber] = course;
    }

    if (loadedCourses.empty()) {
        cout << "Error: no valid courses were found in \"" << fileName << "\"." << endl;
        return false;
    }

    // Replace any previously loaded data only after a successful load,
    // which also prevents duplicates if option 1 is chosen more than once
    courses = loadedCourses;
    return true;
}

//============================================================================
// Printing course information
//============================================================================

/**
 * Print every course in alphanumeric order by course number.
 *
 * No separate sorting step is needed. std::map is a red-black tree that keeps
 * its keys ordered, and iterating from begin() to end() performs an in-order
 * traversal of that tree: every smaller course number is visited before every
 * larger one, so the courses come out sorted from lowest to highest in O(n).
 *
 * @param courses The loaded courses, keyed by course number
 */
void printCourseList(const map<string, Course>& courses) {
    cout << "Here is a sample schedule:" << endl;
    cout << endl;

    for (const auto& entry : courses) {
        const Course& course = entry.second;
        cout << course.courseNumber << ", " << course.title << endl;
    }
}

/**
 * Look up a single course and print its title and prerequisites, formatted
 * to match the sample program output.
 *
 * map::find searches the red-black tree from the root, moving left or right
 * by comparing course numbers, so the lookup takes O(log n) time.
 *
 * @param courses The loaded courses, keyed by course number
 * @param courseNumber The course number the user entered
 */
void printCourseInformation(const map<string, Course>& courses, const string& courseNumber) {
    // Course numbers are stored in uppercase, so "csci400" still matches
    string searchKey = toUpper(trim(courseNumber));

    if (searchKey.empty()) {
        cout << "Please enter a course number, such as CSCI400." << endl;
        return;
    }

    auto found = courses.find(searchKey);

    // The search reached the bottom of the tree without finding a match
    if (found == courses.end()) {
        cout << "Course " << searchKey << " not found." << endl;
        return;
    }

    const Course& course = found->second;

    // Print the requested course's own information first
    cout << course.courseNumber << ", " << course.title << endl;

    // Then print its prerequisites on a separate line
    cout << "Prerequisites: ";

    if (course.prerequisites.empty()) {
        cout << "None";
    }
    else {
        for (size_t i = 0; i < course.prerequisites.size(); i++) {
            // Separate prerequisites with a comma, but not after the last one
            if (i > 0) {
                cout << ", ";
            }
            cout << course.prerequisites[i];
        }
    }

    cout << endl;

    // The directions call for prerequisite titles as well as numbers, so list
    // each prerequisite's full record beneath the line that matches the sample
    for (const string& prereqNumber : course.prerequisites) {
        auto prereq = courses.find(prereqNumber);
        if (prereq != courses.end()) {
            cout << "   " << prereq->second.courseNumber << ", "
                << prereq->second.title << endl;
        }
    }
}

//============================================================================
// Menu
//============================================================================

/**
 * Display the menu options, formatted to match the sample program output.
 */
void displayMenu() {
    cout << endl;
    cout << "   1. Load Data Structure." << endl;
    cout << "   2. Print Course List." << endl;
    cout << "   3. Print Course." << endl;
    cout << "   9. Exit" << endl;
    cout << endl;
    cout << "What would you like to do? ";
}

/**
 * The one and only main() method
 */
int main() {
    // std::map is a red-black tree: a self-balancing binary search tree that
    // keeps courses ordered by course number, as recommended in Project One
    map<string, Course> courses;
    bool dataLoaded = false;

    cout << "Welcome to the course planner." << endl;

    string input;
    int choice = 0;

    while (choice != 9) {
        displayMenu();

        // Stop cleanly if the input stream closes unexpectedly
        if (!getline(cin, input)) {
            break;
        }

        // Anything that is not a whole number is not a valid option
        if (!parseMenuChoice(input, choice)) {
            if (trim(input).empty()) {
                // Nothing was typed, so there is no input to repeat back
                cout << "Please enter a menu option." << endl;
            }
            else {
                cout << trim(input) << " is not a valid option." << endl;
            }
            choice = 0;
            continue;
        }

        switch (choice) {
        case 1: {
            cout << "Enter the name of the course data file: ";
            string fileName;
            getline(cin, fileName);

            if (loadCourses(trim(fileName), courses)) {
                dataLoaded = true;
                // Use "course" for exactly one, "courses" for any other count
                cout << courses.size()
                    << (courses.size() == 1 ? " course loaded." : " courses loaded.")
                    << endl;
            }
            break;
        }

        case 2:
            // The course list cannot be printed until data has been loaded
            if (!dataLoaded) {
                cout << "Please load the data first using option 1." << endl;
            }
            else {
                printCourseList(courses);
            }
            break;

        case 3:
            // A course cannot be looked up until data has been loaded
            if (!dataLoaded) {
                cout << "Please load the data first using option 1." << endl;
            }
            else {
                cout << "What course do you want to know about? ";
                string courseNumber;
                getline(cin, courseNumber);
                printCourseInformation(courses, courseNumber);
            }
            break;

        case 9:
            cout << "Thank you for using the course planner!" << endl;
            break;

        default:
            // Matches the sample output: "8 is not a valid option."
            cout << choice << " is not a valid option." << endl;
            break;
        }
    }

    return 0;
}