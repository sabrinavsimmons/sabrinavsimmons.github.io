//============================================================================
// Name        : CoursePlanner.h
// Author      : Sabrina Simmons
// Description : Treats the courses as a directed graph, where an edge runs
//               from each prerequisite to the course that requires it, and
//               uses Kahn's algorithm for topological sorting to find an
//               order in which every course can be taken. Any course that
//               never becomes available is part of, or depends on, a
//               circular prerequisite chain, so the same pass also detects
//               cycles, including a course that lists itself.
//============================================================================

#ifndef COURSE_PLANNER_H
#define COURSE_PLANNER_H

#include <functional>
#include <map>
#include <queue>
#include <string>
#include <vector>

#include "AVLTree.h"
#include "Course.h"

// The result of planning: a valid course order, plus any courses that can
// never be scheduled because of circular prerequisites
struct CoursePlan {
    std::vector<std::string> order;
    std::vector<std::string> blocked;

    bool hasCycle() const { return !blocked.empty(); }
};

// Kahn's algorithm. Each course starts with an "in-degree" equal to its
// number of prerequisites. Courses with none are ready to take. Taking a
// course lowers the in-degree of every course that requires it, and any
// course that reaches zero becomes ready.
//
// Ready courses are kept in a min-heap so that, among the courses available
// at each step, the lowest course number is always chosen first. That makes
// the plan predictable for an advisor, at the cost of O((V + E) log V) time
// instead of the O(V + E) a plain queue would give, where V is the number of
// courses and E is the number of prerequisite links.
inline CoursePlan buildCoursePlan(const AVLTree<std::string, Course>& courses) {
    std::map<std::string, int> inDegree;
    std::map<std::string, std::vector<std::string>> requiredBy;

    courses.inOrder([&](const Course& course) {
        inDegree[course.courseNumber] += static_cast<int>(course.prerequisites.size());
        for (const std::string& prereq : course.prerequisites) {
            inDegree[prereq] += 0;  // make sure every course has an entry
            requiredBy[prereq].push_back(course.courseNumber);
        }
        });

    std::priority_queue<std::string, std::vector<std::string>, std::greater<std::string>> ready;
    for (const auto& entry : inDegree) {
        if (entry.second == 0) {
            ready.push(entry.first);
        }
    }

    CoursePlan plan;
    while (!ready.empty()) {
        std::string current = ready.top();
        ready.pop();
        plan.order.push_back(current);

        auto dependents = requiredBy.find(current);
        if (dependents == requiredBy.end()) {
            continue;
        }
        for (const std::string& next : dependents->second) {
            inDegree[next]--;
            if (inDegree[next] == 0) {
                ready.push(next);
            }
        }
    }

    // Any course still waiting on a prerequisite is stuck in a cycle
    for (const auto& entry : inDegree) {
        if (entry.second > 0) {
            plan.blocked.push_back(entry.first);
        }
    }
    return plan;
}

#endif