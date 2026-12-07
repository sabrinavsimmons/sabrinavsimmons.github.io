# Sabrina Simmons: CS-499 Capstone ePortfolio

This repository hosts my SNHU Computer Science Capstone ePortfolio and all of its original and enhanced code.

**Live site:** https://sabrinavsimmons.github.io

| Enhancement | Category | Enhanced code | Original code |
|---|---|---|---|
| One | Software Design and Engineering | [enhanced](enhancement-one-software-design/enhanced) | [original](enhancement-one-software-design/original) |
| Two | Algorithms and Data Structures | [enhanced](enhancement-two-algorithms/enhanced) | [original](enhancement-two-algorithms/original) |
| Three | Databases | Coming soon | Coming soon |

## Enhancement One: Inventory App (Java, Android)

Originally built for CS-360 Mobile Architecture and Programming.

- Refactored the login screen to the MVVM pattern with a ViewModel and LiveData
- Added a shared input validator used across screens
- Added a login lockout: 5 failed attempts locks the account for 5 minutes
- Made the database upgrade safe, so existing user data is kept
- Added 21 new unit tests

To run it, open the `enhancement-one-software-design/enhanced` folder in Android Studio.

## Enhancement Two: ABCU Advising Program (C++)

Originally built for CS-300 Data Structures and Algorithms.

- Built a custom AVL tree with all four rotation cases to replace std::map
- Added Kahn's algorithm to print a valid course order and detect circular prerequisites
- Benchmarked an ordinary BST, the AVL tree, and std::map on sorted and shuffled data
- Split the file loader into smaller functions and replaced magic numbers with named constants

To run it, build `enhancement-two-algorithms/enhanced/ProjectTwo.cpp` with the header files in the same folder, then choose option 5 to run the benchmark.
