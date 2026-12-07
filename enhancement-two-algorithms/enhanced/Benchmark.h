//============================================================================
// Name        : Benchmark.h
// Author      : Sabrina Simmons
// Description : Measures how long an ordinary binary search tree, the custom
//               AVL tree, and std::map take to insert and then find the same
//               keys, using both sorted and shuffled input. Sorted input is
//               the worst case for an unbalanced tree, and real course files
//               are often sorted by course number, so this shows with real
//               numbers why balancing matters.
//============================================================================

#ifndef BENCHMARK_H
#define BENCHMARK_H

#include <algorithm>
#include <chrono>
#include <iomanip>
#include <iostream>
#include <map>
#include <random>
#include <sstream>
#include <string>
#include <vector>

#include "AVLTree.h"
#include "BinarySearchTree.h"

namespace benchmark {

    struct Result {
        double insertMs = 0.0;
        double searchMs = 0.0;
        int height = 0;          // 0 means not reported (std::map)
        size_t found = 0;        // how many of the searches succeeded
    };

    using Clock = std::chrono::steady_clock;

    inline double millisecondsSince(Clock::time_point start) {
        return std::chrono::duration<double, std::milli>(Clock::now() - start).count();
    }

    // Times any tree with insert, find, and height methods
    template <typename Tree>
    Result timeTree(const std::vector<std::string>& keys) {
        Result result;
        Tree tree;

        Clock::time_point start = Clock::now();
        for (size_t i = 0; i < keys.size(); i++) {
            tree.insert(keys[i], static_cast<int>(i));
        }
        result.insertMs = millisecondsSince(start);

        start = Clock::now();
        for (const std::string& key : keys) {
            if (tree.find(key) != nullptr) {
                result.found++;
            }
        }
        result.searchMs = millisecondsSince(start);

        result.height = tree.height();
        return result;
    }

    // std::map has a different interface, so it gets its own timing function
    inline Result timeStdMap(const std::vector<std::string>& keys) {
        Result result;
        std::map<std::string, int> map;

        Clock::time_point start = Clock::now();
        for (size_t i = 0; i < keys.size(); i++) {
            map.emplace(keys[i], static_cast<int>(i));
        }
        result.insertMs = millisecondsSince(start);

        start = Clock::now();
        for (const std::string& key : keys) {
            if (map.find(key) != map.end()) {
                result.found++;
            }
        }
        result.searchMs = millisecondsSince(start);
        return result;
    }

    // Builds keys that look like course numbers, such as CRS000042, already in
    // sorted order
    inline std::vector<std::string> makeSortedKeys(size_t count) {
        std::vector<std::string> keys;
        keys.reserve(count);
        for (size_t i = 0; i < count; i++) {
            std::ostringstream key;
            key << "CRS" << std::setw(6) << std::setfill('0') << i;
            keys.push_back(key.str());
        }
        return keys;
    }

    inline void printRow(std::ostream& out, const std::string& structure, const std::string& order,
        size_t count, const Result& result) {
        out << std::left << std::setw(20) << structure
            << std::setw(10) << order
            << std::right << std::setw(8) << count
            << std::setw(13) << std::fixed << std::setprecision(2) << result.insertMs
            << std::setw(13) << result.searchMs
            << std::setw(9);
        if (result.height > 0) {
            out << result.height;
        }
        else {
            out << "-";
        }
        out << std::endl;
    }

    // Runs every combination and prints a results table
    inline void run(std::ostream& out) {
        const std::vector<size_t> sizes = { 1000, 5000, 10000 };

        // A fixed seed makes the shuffled order the same on every run, so
        // results can be compared fairly between runs
        std::mt19937 generator(499);

        out << std::endl;
        out << "Benchmark: insert every key, then find every key (times in milliseconds)" << std::endl;
        out << "Tip: build in Release mode for realistic timings." << std::endl;
        out << std::endl;
        out << std::left << std::setw(20) << "Structure"
            << std::setw(10) << "Input"
            << std::right << std::setw(8) << "Keys"
            << std::setw(13) << "Insert ms"
            << std::setw(13) << "Search ms"
            << std::setw(9) << "Height" << std::endl;
        out << std::string(73, '-') << std::endl;

        bool allFound = true;
        bool allBalanced = true;

        for (size_t count : sizes) {
            std::vector<std::string> sorted = makeSortedKeys(count);
            std::vector<std::string> shuffled = sorted;
            std::shuffle(shuffled.begin(), shuffled.end(), generator);

            const std::vector<std::string>* inputs[] = { &sorted, &shuffled };
            const char* labels[] = { "Sorted", "Shuffled" };

            for (int i = 0; i < 2; i++) {
                const std::vector<std::string>& keys = *inputs[i];

                Result bst = timeTree<BinarySearchTree<std::string, int>>(keys);
                Result avl = timeTree<AVLTree<std::string, int>>(keys);
                Result stdMap = timeStdMap(keys);

                printRow(out, "Ordinary BST", labels[i], count, bst);
                printRow(out, "AVL tree (custom)", labels[i], count, avl);
                printRow(out, "std::map", labels[i], count, stdMap);

                allFound = allFound && bst.found == count && avl.found == count && stdMap.found == count;

                // Confirms the AVL property held on this input
                AVLTree<std::string, int> check;
                for (size_t k = 0; k < keys.size(); k++) {
                    check.insert(keys[k], static_cast<int>(k));
                }
                allBalanced = allBalanced && check.isBalanced();
            }
            out << std::string(73, '-') << std::endl;
        }

        out << "Every lookup found its key: " << (allFound ? "yes" : "NO") << std::endl;
        out << "AVL tree stayed balanced on every input: " << (allBalanced ? "yes" : "NO") << std::endl;
    }

}  // namespace benchmark

#endif