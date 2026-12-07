# Sabrina Simmons: CS-499 Capstone ePortfolio

This repository hosts my SNHU Computer Science Capstone ePortfolio and all of its original and enhanced code.

**Live site:** https://sabrinavsimmons.github.io

| Enhancement | Category | Enhanced code | Original code |
|---|---|---|---|
| One | Software Design and Engineering | [enhanced](enhancement-one-software-design/enhanced) | [original](enhancement-one-software-design/original) |
| Two | Algorithms and Data Structures | [enhanced](enhancement-two-algorithms/enhanced) | [original](enhancement-two-algorithms/original) |
| Three | Databases | [enhanced](enhancement-three-databases/enhanced) | [original](enhancement-three-databases/original) |

## Enhancement One: Inventory App (Java, Android)

Originally built for CS-360 Mobile Architecture and Programming.

- Refactored the login and inventory screens to the MVVM pattern with ViewModels and LiveData
- Moved database work off the main thread
- Added a shared input validator used across screens
- Added a login lockout: 5 failed attempts locks the account for 5 minutes
- Made the database upgrade safe, so existing user data is kept
- Replaced SMS alerts with on-device notifications, removing the SEND_SMS permission and stored phone number
- Added 38 new unit tests

To run it, open the `enhancement-one-software-design/enhanced` folder in Android Studio.

## Enhancement Two: ABCU Advising Program (C++)

Originally built for CS-300 Data Structures and Algorithms.

- Built a custom AVL tree with all four rotation cases to replace std::map
- Added Kahn's algorithm to print a valid course order and detect circular prerequisites
- Benchmarked an ordinary BST, the AVL tree, and std::map on sorted and shuffled data
- Split the file loader into smaller functions and replaced magic numbers with named constants

To run it, build `enhancement-two-algorithms/enhanced/ProjectTwo.cpp` with the header files in the same folder, then choose option 5 to run the benchmark.

## Enhancement Three: Grazioso Salvare Dashboard (Python, MongoDB)

Originally built for CS-340 Client/Server Development.

- Enabled MongoDB access control with least-privilege accounts, including a read-only dashboard role
- Moved credentials out of the code into a private settings file
- Added allow-list validation that blocks NoSQL injection operators
- Added a JSON Schema validator, a compound index, and a server-side aggregation pipeline
- Added 24 automated tests; `database_enhancements.js` records every database change

The password in the original notebook has been redacted for this public repository.

## Narratives and Self-Assessment

The `narratives` folder holds the Word documents for this ePortfolio:

- [Professional Self-Assessment](narratives/Professional_Self-Assessment.docx)
- [Enhancement One Narrative](narratives/Enhancement_One_Narrative.docx)
- [Enhancement Two Narrative](narratives/Enhancement_Two_Narrative.docx)
- [Enhancement Three Narrative](narratives/Enhancement_Three_Narrative.docx)

## Code Review

[Watch the code review video](https://drive.google.com/file/d/1SDyRudsKZPdm6fXoIBTH2bvX7DXz8jEc/view?usp=sharing), which walks through the original code of all three artifacts and the planned enhancements.
