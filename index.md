Welcome to my professional ePortfolio for CS 499: Computer Science Capstone. This portfolio
showcases enhanced software artifacts in software design and engineering, algorithms and
data structures, and databases, with a focus on secure design.

## Professional Self-Assessment
*Coming in Module Seven.*

## Code Review

Before enhancing each artifact, I recorded a code review that walks through the original code of all three, analyzes it using a structured code review checklist, and explains the planned enhancements.

[Watch the code review video](https://drive.google.com/file/d/1SDyRudsKZPdm6fXoIBTH2bvX7DXz8jEc/view?usp=sharing)

- **Software Design and Engineering:** CS-360 Inventory App (Java, Android)
- **Algorithms and Data Structures:** CS-300 ABCU Advising Program (C++)
- **Databases:** CS-340 Grazioso Salvare Dashboard (Python, MongoDB)

## Enhancements

| Category | Artifact | Status |
|---|---|---|
| Software Design and Engineering | CS-360 Inventory App (Java, Android) | [Published](#enhancement-one-software-design-and-engineering) |
| Algorithms and Data Structures | CS-300 ABCU Advising Program (C++) | [Published](#enhancement-two-algorithms-and-data-structures) |
| Databases | CS-340 Grazioso Salvare Dashboard (Python, MongoDB) | Completed; publishing soon |

The original and enhanced code for each artifact is available in this site's [GitHub repository](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io).

## Enhancement One: Software Design and Engineering

**Artifact:** Inventory App (Java, Android), originally built for CS-360 Mobile Architecture and Programming

The original app worked, but the login screen mixed the user interface, input checks, and database calls in one class, which made it hard to test or change safely. For this enhancement, I refactored the login screen to the Model-View-ViewModel (MVVM) pattern. The ViewModel now holds the login logic and reports results through LiveData, so the screen only displays what the ViewModel tells it. Seeing that separation in practice showed me why MVVM is a best practice: once the logic was out of the screen, I could test it directly without running the app.

I also strengthened security and reliability. I added a login lockout that blocks an account for five minutes after five failed attempts, moved input checks into one shared validator, and made the database upgrade safe so it keeps existing user data instead of erasing it. To confirm every change, I wrote 21 new unit tests covering the validator, the ViewModel, and the lockout rules.

This enhancement demonstrates my ability to design maintainable software, apply a security mindset to authentication, and verify my work through testing.

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-one-software-design/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-one-software-design/original)
  
## Enhancement Two: Algorithms and Data Structures

**Artifact:** ABCU Advising Program (C++), originally built for CS-300 Data Structures and Algorithms

The original program stored courses in a std::map and loaded them with one long function that handled four separate jobs. For this enhancement, I built my own AVL tree, a self-balancing binary search tree that uses all four rotation cases to keep its height close to log n, and used it in place of std::map. I also added Kahn's algorithm, a topological sort that prints a valid order for taking courses and detects circular prerequisites, including a course that lists itself as its own prerequisite. Finally, I split the file loader into smaller functions and replaced the menu's magic numbers with named constants.

To prove the value of the AVL tree instead of just claiming it, I benchmarked it against an ordinary binary search tree and std::map, using 10,000 course keys in sorted and shuffled order in a Release build.

| Structure | Input | Insert (ms) | Search (ms) | Tree height |
|---|---|---|---|---|
| Ordinary BST | Sorted | 608.60 | 647.32 | 10,000 |
| AVL tree (custom) | Sorted | 5.77 | 2.37 | 14 |
| std::map | Sorted | 2.94 | 2.10 | n/a |
| Ordinary BST | Shuffled | 3.41 | 3.77 | 30 |
| AVL tree (custom) | Shuffled | 4.38 | 3.30 | 16 |
| std::map | Shuffled | 3.35 | 3.22 | n/a |

With sorted input, which is realistic because data exported from another system is often already in order, the ordinary BST collapsed into a chain 10,000 levels tall, and searching it took 647 milliseconds. The AVL tree stayed 14 levels tall and searched the same keys in 2.37 milliseconds, about 270 times faster. With shuffled input, all three structures performed similarly, and the AVL tree's inserts were slightly slower because of its rotation work. That trade-off is the point of a balanced tree: it accepts a small, steady cost to guarantee it never reaches the worst case. The standard library's std::map was slightly faster still, which showed me how well optimized library structures are, and building my own tree taught me exactly what they do behind the scenes.

This enhancement demonstrates my ability to design and evaluate data structures, measure performance instead of assuming it, and treat bad input data as a reliability and security concern.

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-two-algorithms/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-two-algorithms/original)

## Contact
- [GitHub](https://github.com/sabrinavsimmons)
- [LinkedIn](https://www.linkedin.com/in/sabrina-simmons-830095a1)
