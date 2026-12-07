//============================================================================
// Name        : ProjectTwo.cpp
// Author      : Sabrina Simmons
// Course      : CS-499 Computer Science Capstone (enhanced from CS-300)
// Description : ABCU advising assistance program. Loads course data from a
//               CSV file into a custom AVL tree, lets advisors print a sorted
//               course list or look up a single course, builds a valid
//               course plan with Kahn's algorithm (which also detects
//               circular prerequisites), and benchmarks the AVL tree against
//               an ordinary binary search tree and std::map.
//
// Enhancements for CS-499 Milestone Three:
//   - Replaced std::map with a custom AVL tree (AVLTree.h)
//   - Added topological sorting and cycle detection (CoursePlanner.h)
//   - Added a benchmark comparing tree performance (Benchmark.h)
//   - Split the file loader into smaller functions, removed duplicate
//     prerequisites, and replaced menu magic numbers with named constants
//============================================================================

#include <cctype>
#include <fstream>
#include <iostream>
#include <set>
#include <string>
#include <utility>
#include <vector>

#include "AVLTree.h"
#include "Benchmark.h"
#include "Course.h"
#include "CoursePlanner.h"

using namespace std;

// The courses are stored in the custom AVL tree, keyed by course number
using CourseTree = AVLTree<string, Course>;

//============================================================================
// Menu options
//============================================================================

// Named constants keep the menu text and the switch statement in sync, so a
// menu number only has to be changed in one place
const int MENU_LOAD = 1;
const int MENU_PRINT_LIST = 2;
const int MENU_PRINT_COURSE = 3;
const int MENU_PRINT_PLAN = 4;
const int MENU_BENCHMARK = 5;
const int MENU_EXIT = 9;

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

// The original loadCourses function did everything in about 100 lines. It is
// now split into smaller steps that each have one job, which makes each step
// easier to read, test, and change.

/**
 * Read every non-blank line of a file. A hidden byte-order mark that some
 * editors add to the start of a file is removed so the first course number
 * is read correctly.
 *
 * @param fileName The name of the CSV file to read
 * @param lines Filled with each non-blank line and its line number
 * @return True if the file could be opened
 */
bool readLines(const string& fileName, vector<pair<int, string>>& lines) {
    ifstream file(fileName);
    if (!file.is_open()) {
        cout << "Error: could not open file \"" << fileName << "\"." << endl;
        return false;
    }

    string line;
    int lineNumber = 0;
    while (getline(file, line)) {
        lineNumber++;
        if (lineNumber == 1 && line.size() >= 3 &&
            line.compare(0, 3, "\xEF\xBB\xBF") == 0) {
            line = line.substr(3);
        }
        // Skip blank lines rather than treating them as errors
        if (!trim(line).empty()) {
            lines.push_back(make_pair(lineNumber, line));
        }
    }
    return true;
}

/**
 * Pass 1: check that every line has a course number and a title, reject
 * duplicate course numbers, and record every valid course number. A
 * prerequisite can appear on a later line than the course that lists it, so
 * the full set of course numbers is needed before prerequisites are checked.
 *
 * @param lines The non-blank lines from the file
 * @param parsedLines Filled with the tokens of each valid line
 * @param validCourseNumbers Filled with every valid course number
 */
void checkCourseLines(const vector<pair<int, string>>& lines,
    vector<vector<string>>& parsedLines,
    set<string>& validCourseNumbers) {
    for (const auto& entry : lines) {
        vector<string> tokens = splitLine(entry.second);

        if (tokens.size() < 2 || tokens[0].empty() || tokens[1].empty()) {
            cout << "Error on line " << entry.first
                << ": a course must have a course number and a title." << endl;
            continue;
        }

        tokens[0] = toUpper(tokens[0]);

        // A course number listed twice would overwrite the first entry
        if (validCourseNumbers.count(tokens[0]) > 0) {
            cout << "Error on line " << entry.first << ": course "
                << tokens[0] << " is listed more than once." << endl;
            continue;
        }

        validCourseNumbers.insert(tokens[0]);
        parsedLines.push_back(tokens);
    }
}

/**
 * Pass 2: create a Course for each valid line, keeping only prerequisites
 * that exist in the file and removing any listed twice, then insert it into
 * the AVL tree.
 *
 * @param parsedLines The tokens of each valid line from pass 1
 * @param validCourseNumbers Every valid course number from pass 1
 * @param courses The tree to fill
 */
void buildCourses(const vector<vector<string>>& parsedLines,
    const set<string>& validCourseNumbers,
    CourseTree& courses) {
    for (const vector<string>& tokens : parsedLines) {
        Course course;
        course.courseNumber = tokens[0];
        course.title = tokens[1];
        set<string> alreadyListed;

        for (size_t i = 2; i < tokens.size(); i++) {
            string prereqNumber = toUpper(tokens[i]);

            // Empty fields, such as trailing commas, mean "no prerequisite here"
            if (prereqNumber.empty()) {
                continue;
            }
            if (validCourseNumbers.count(prereqNumber) == 0) {
                cout << "Error: prerequisite " << prereqNumber << " for course "
                    << course.courseNumber << " does not exist in the file." << endl;
                continue;
            }
            // A prerequisite listed twice would be counted twice by the planner
            if (!alreadyListed.insert(prereqNumber).second) {
                continue;
            }
            course.prerequisites.push_back(prereqNumber);
        }

        courses.insert(course.courseNumber, course);
    }
}

/**
 * Warn the advisor about any courses that can never be taken because of
 * circular prerequisites. The original program accepted these silently.
 *
 * @param courses The loaded courses
 */
void reportCircularPrerequisites(const CourseTree& courses) {
    CoursePlan plan = buildCoursePlan(courses);
    if (!plan.hasCycle()) {
        return;
    }

    cout << "Warning: these courses have circular prerequisites, directly or "
        << "through another course, and can never be taken:" << endl;
    for (const string& courseNumber : plan.blocked) {
        cout << "   " << courseNumber << endl;
    }
}

/**
 * Load and validate a course file. Courses are loaded into a temporary tree
 * first, so a missing or unreadable file leaves any previously loaded data
 * untouched.
 *
 * @param fileName The name of the CSV file to load
 * @param courses The tree to replace after a successful load
 * @return True if the file was opened and at least one course was loaded
 */
bool loadCourses(const string& fileName, CourseTree& courses) {
    vector<pair<int, string>> lines;
    if (!readLines(fileName, lines)) {
        return false;
    }

    vector<vector<string>> parsedLines;
    set<string> validCourseNumbers;
    checkCourseLines(lines, parsedLines, validCourseNumbers);

    CourseTree loadedCourses;
    buildCourses(parsedLines, validCourseNumbers, loadedCourses);

    if (loadedCourses.empty()) {
        cout << "Error: no valid courses were found in \"" << fileName << "\"." << endl;
        return false;
    }

    reportCircularPrerequisites(loadedCourses);

    // Replace any previously loaded data only after a successful load
    courses = std::move(loadedCourses);
    return true;
}

//============================================================================
// Printing course information
//============================================================================

/**
 * Print every course in alphanumeric order by course number. The AVL tree
 * keeps its keys ordered, so an in-order traversal visits the courses from
 * lowest to highest number in O(n), with no separate sorting step.
 *
 * @param courses The loaded courses
 */
void printCourseList(const CourseTree& courses) {
    cout << "Here is a sample schedule:" << endl;
    cout << endl;

    courses.inOrder([](const Course& course) {
        cout << course.courseNumber << ", " << course.title << endl;
        });
}

/**
 * Look up a single course and print its title and prerequisites. The AVL
 * tree's height stays O(log n), so the lookup takes O(log n) time.
 *
 * @param courses The loaded courses
 * @param courseNumber The course number the user entered
 */
void printCourseInformation(const CourseTree& courses, const string& courseNumber) {
    // Course numbers are stored in uppercase, so "csci400" still matches
    string searchKey = toUpper(trim(courseNumber));

    if (searchKey.empty()) {
        cout << "Please enter a course number, such as CSCI400." << endl;
        return;
    }

    const Course* course = courses.find(searchKey);
    if (course == nullptr) {
        cout << "Course " << searchKey << " not found." << endl;
        return;
    }

    cout << course->courseNumber << ", " << course->title << endl;
    cout << "Prerequisites: ";

    if (course->prerequisites.empty()) {
        cout << "None";
    }
    else {
        for (size_t i = 0; i < course->prerequisites.size(); i++) {
            if (i > 0) {
                cout << ", ";
            }
            cout << course->prerequisites[i];
        }
    }
    cout << endl;

    // List each prerequisite's full title beneath the summary line
    for (const string& prereqNumber : course->prerequisites) {
        const Course* prereq = courses.find(prereqNumber);
        if (prereq != nullptr) {
            cout << "   " << prereq->courseNumber << ", " << prereq->title << endl;
        }
    }
}

/**
 * Print an order in which a student could take every course, so that each
 * course comes after all of its prerequisites.
 *
 * @param courses The loaded courses
 */
void printCoursePlan(const CourseTree& courses) {
    CoursePlan plan = buildCoursePlan(courses);

    cout << "Here is an order in which every course can be taken:" << endl;
    cout << endl;

    for (size_t i = 0; i < plan.order.size(); i++) {
        const Course* course = courses.find(plan.order[i]);
        cout << (i + 1) << ". " << plan.order[i];
        if (course != nullptr) {
            cout << ", " << course->title;
        }
        cout << endl;
    }

    if (plan.hasCycle()) {
        cout << endl;
        cout << "These courses cannot be scheduled because of circular prerequisites:" << endl;
        for (const string& courseNumber : plan.blocked) {
            cout << "   " << courseNumber << endl;
        }
    }
}

//============================================================================
// Menu
//============================================================================

/**
 * Display the menu options, built from the named constants above.
 */
void displayMenu() {
    cout << endl;
    cout << "   " << MENU_LOAD << ". Load Data Structure." << endl;
    cout << "   " << MENU_PRINT_LIST << ". Print Course List." << endl;
    cout << "   " << MENU_PRINT_COURSE << ". Print Course." << endl;
    cout << "   " << MENU_PRINT_PLAN << ". Print Course Plan." << endl;
    cout << "   " << MENU_BENCHMARK << ". Run Data Structure Benchmark." << endl;
    cout << "   " << MENU_EXIT << ". Exit" << endl;
    cout << endl;
    cout << "What would you like to do? ";
}

/**
 * The one and only main() method
 */
int main() {
    CourseTree courses;
    bool dataLoaded = false;

    cout << "Welcome to the course planner." << endl;

    string input;
    int choice = 0;

    while (choice != MENU_EXIT) {
        displayMenu();

        // Stop cleanly if the input stream closes unexpectedly
        if (!getline(cin, input)) {
            break;
        }

        // Anything that is not a whole number is not a valid option
        if (!parseMenuChoice(input, choice)) {
            if (trim(input).empty()) {
                cout << "Please enter a menu option." << endl;
            }
            else {
                cout << trim(input) << " is not a valid option." << endl;
            }
            choice = 0;
            continue;
        }

        switch (choice) {
        case MENU_LOAD: {
            cout << "Enter the name of the course data file: ";
            string fileName;
            getline(cin, fileName);

            if (loadCourses(trim(fileName), courses)) {
                dataLoaded = true;
                cout << courses.size()
                    << (courses.size() == 1 ? " course loaded." : " courses loaded.")
                    << endl;
            }
            break;
        }

        case MENU_PRINT_LIST:
            if (!dataLoaded) {
                cout << "Please load the data first using option " << MENU_LOAD << "." << endl;
            }
            else {
                printCourseList(courses);
            }
            break;

        case MENU_PRINT_COURSE:
            if (!dataLoaded) {
                cout << "Please load the data first using option " << MENU_LOAD << "." << endl;
            }
            else {
                cout << "What course do you want to know about? ";
                string courseNumber;
                getline(cin, courseNumber);
                printCourseInformation(courses, courseNumber);
            }
            break;

        case MENU_PRINT_PLAN:
            if (!dataLoaded) {
                cout << "Please load the data first using option " << MENU_LOAD << "." << endl;
            }
            else {
                printCoursePlan(courses);
            }
            break;

        case MENU_BENCHMARK:
            // The benchmark builds its own test data, so no file is needed
            benchmark::run(cout);
            break;

        case MENU_EXIT:
            cout << "Thank you for using the course planner!" << endl;
            break;

        default:
            cout << choice << " is not a valid option." << endl;
            break;
        }
    }

    return 0;
}