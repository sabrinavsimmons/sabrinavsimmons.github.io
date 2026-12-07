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
| Databases | CS-340 Grazioso Salvare Dashboard (Python, MongoDB) | [Published](#enhancement-three-databases) |

The original and enhanced code for each artifact is available in this site's [GitHub repository](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io).

## Enhancement One: Software Design and Engineering

**Artifact:** Inventory App (Java, Android), originally built for CS-360 Mobile Architecture and Programming

The original app worked, but the login screen mixed the user interface, input checks, and database calls in one class, which made it hard to test or change safely. For this enhancement, I refactored the login screen to the Model-View-ViewModel (MVVM) pattern. The ViewModel now holds the login logic and reports results through LiveData, so the screen only displays what the ViewModel tells it. Seeing that separation in practice showed me why MVVM is a best practice: once the logic was out of the screen, I could test it directly without running the app.

I also strengthened security and reliability. I added a login lockout that blocks an account for five minutes after five failed attempts, moved input checks into one shared validator, and made the database upgrade safe so it keeps existing user data instead of erasing it. To confirm every change, I wrote 21 new unit tests covering the validator, the ViewModel, and the lockout rules.

This enhancement demonstrates my ability to design maintainable software, apply a security mindset to authentication, and verify my work through testing.

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-one-software-design/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-one-software-design/original)
- [Read the full narrative (Word document)](narratives/Enhancement_One_Narrative.docx)
  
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
- [Read the full narrative (Word document)](narratives/Enhancement_Two_Narrative.docx)

## Enhancement Three: Databases

**Artifact:** Grazioso Salvare Dashboard (Python, MongoDB), originally built for CS-340 Client/Server Development

The original dashboard worked, but its database layer had serious gaps. The notebook stored the database password in plain text, the CRUD module passed any query straight to MongoDB, the collection had no rules for what a valid record looks like, and the server itself had access control turned off, so anyone on the machine could read, change, or delete every record without a password.

For this enhancement, I enabled access control and created least-privilege accounts, so the dashboard now logs in with a read-only role that can only search the animals collection. I moved the credentials out of the code into a private settings file, added allow-list validation that blocks NoSQL injection operators such as $where, and added a JSON Schema validator after profiling the data, which revealed 18 numeric names, 36 whole-number ages, and one impossible negative age. I also added a compound index and moved the pie chart's breed counting into a server-side aggregation pipeline. Twenty-four automated tests confirmed every change against the live database.

The compound index made each rescue search examine only the records it returns:

| Rescue filter | Records returned | Examined before | Examined after |
|---|---|---|---|
| Water | 17 | 608 | 17 |
| Mountain | 5 | 47 | 5 |
| Disaster | 4 | 36 | 4 |

The biggest lesson was that a login in the code does not mean the database is protected. Security has to be checked at the server, not assumed from the code.

This enhancement demonstrates my ability to secure a database with least privilege, validate untrusted input, design indexes based on measured results, and verify my work through testing.

*The password in the original notebook has been redacted for this public repository.*

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-three-databases/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-three-databases/original)
- [Read the full narrative (Word document)](narratives/Enhancement_Three_Narrative.docx)

## Contact
- [GitHub](https://github.com/sabrinavsimmons)
- [LinkedIn](https://www.linkedin.com/in/sabrina-simmons-830095a1)
