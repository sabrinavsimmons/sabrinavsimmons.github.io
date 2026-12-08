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

To run it (Android Studio, with an emulator or device running Android 8.0 or later):

1. In Android Studio, choose **File > Open** and select the `enhancement-one-software-design/enhanced` folder. Let Gradle finish syncing.
2. Choose an emulator or a connected device, then click **Run**.
3. On the login screen, tap **Create Account** and choose a password of at least 8 characters, then log in.
4. Add a few items, then lower one item's quantity to 5 or less to trigger a stock alert. On the **Stock Alerts** screen (bell icon), tap **Enable Stock Alerts** to allow notifications.
5. Run the unit tests by right-clicking the `com.cs360.inventoryapp (test)` package and choosing **Run Tests**, or from the `enhanced` folder with `sh gradlew test` on macOS or Linux, or `gradlew.bat test` on Windows.

## Enhancement Two: ABCU Advising Program (C++)

Originally built for CS-300 Data Structures and Algorithms.

- Built a custom AVL tree with all four rotation cases to replace std::map
- Added Kahn's algorithm to print a valid course order and detect circular prerequisites
- Benchmarked an ordinary BST, the AVL tree, and std::map on sorted and shuffled data
- Split the file loader into smaller functions and replaced magic numbers with named constants

To run it (any C++17 compiler, such as Visual Studio or g++):

1. Build from the `enhancement-two-algorithms/enhanced` folder, for example with
   `g++ -std=c++17 -O2 ProjectTwo.cpp -o advising`, or by adding the `.cpp` and header files to a Visual Studio project and building in **Release** mode for realistic benchmark timings.
2. Run the program and choose **1**, then enter `CS 300 ABCU_Advising_Program_Input.csv` to load the 8 sample courses.
3. Choose **2** to list the courses in order, **3** to look up one course and its prerequisites, or **4** to print a valid order for taking every course.
4. To see cycle detection, choose **1** again and enter `cycle_test.csv`. The program flags CSCI500, CSCI600, and CSCI999 (which lists itself as a prerequisite) as circular and leaves them out of the course plan.
5. Choose **5** to run the benchmark comparing an ordinary binary search tree, the AVL tree, and std::map on 1,000, 5,000, and 10,000 sorted and shuffled keys.

## Enhancement Three: Grazioso Salvare Dashboard (Python, MongoDB)

Originally built for CS-340 Client/Server Development.

- Enabled MongoDB access control with least-privilege accounts, including a read-only dashboard role
- Moved credentials out of the code into a private settings file
- Added allow-list validation that blocks NoSQL injection operators
- Added a JSON Schema validator, a compound index, and a server-side aggregation pipeline
- Added 24 automated tests; `database_enhancements.js` records every database change

The password in the original notebook has been redacted for this public repository.

To run it (MongoDB 7 or later and Python 3):

1. Restore the data, which also restores the index and schema validator:
   `mongorestore --gzip --archive=enhancement-three-databases/data/aac_backup.gz`
2. Create the accounts and role by running `mongosh enhancement-three-databases/enhanced/database_enhancements.js` (it asks for each password at a hidden prompt), then enable `security.authorization` in `mongod.conf` and restart MongoDB.
3. Create a private settings file at `~/.aac.env` with two lines, `AAC_USER=aacreader` and `AAC_PASS=` followed by the password you chose, and limit it to your account with `chmod 600 ~/.aac.env`.
4. Install the Python packages: `pip install -r enhancement-three-databases/enhanced/requirements.txt`
5. Run the tests from the `enhanced` folder: `python3 test_crud.py`
6. Open `ProjectTwoDashboard.ipynb` in Jupyter, run all cells, and open the dashboard link printed at the end.

## Narratives and Self-Assessment

The `narratives` folder holds the Word documents for this ePortfolio:

- [Professional Self-Assessment](narratives/Professional_Self-Assessment.docx)
- [Enhancement One Narrative](narratives/Enhancement_One_Narrative.docx)
- [Enhancement Two Narrative](narratives/Enhancement_Two_Narrative.docx)
- [Enhancement Three Narrative](narratives/Enhancement_Three_Narrative.docx)

## Code Review

[Watch the code review video](https://drive.google.com/file/d/1SDyRudsKZPdm6fXoIBTH2bvX7DXz8jEc/view?usp=sharing), which walks through the original code of all three artifacts and the planned enhancements.
