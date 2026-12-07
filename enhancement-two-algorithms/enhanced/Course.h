//============================================================================
// Name        : Course.h
// Author      : Sabrina Simmons
// Description : The data stored for each course in the advising program.
//============================================================================

#ifndef COURSE_H
#define COURSE_H

#include <string>
#include <vector>

// Holds the data from a single line of the course file
struct Course {
    std::string courseNumber;                // for example, CSCI200
    std::string title;                       // for example, Data Structures
    std::vector<std::string> prerequisites;  // zero or more course numbers
};

#endif
