I am Sabrina Simmons, a computer science student specializing in information security, and I focus on building software that is secure, tested, and dependable. This ePortfolio, created for my CS 499 Computer Science Capstone, showcases three enhanced projects in software design and engineering, algorithms and data structures, and databases. Start with my professional self-assessment below, then explore each enhancement's original code, enhanced code, and full narrative.

## Professional Self-Assessment

For more than ten years, I worked as a claims adjuster for major insurance carriers, holding adjuster licenses in eleven states. I was good at the work because I never accepted the first explanation; I followed the evidence until the story made sense. A colleague noticed that my methodical, skeptical approach to investigation was exactly how security professionals think, and encouraged me to pursue security. That conversation changed my direction. I went back to school, earned an Associate of Science in Cybersecurity, and am now completing my Bachelor of Science in Computer Science with a concentration in Information Security. Building this ePortfolio showed me that the habits I developed in claims are the foundation of strong security work. My goal is to begin my technical career as a security operations center (SOC) analyst and grow into security engineering.

My program was fully online, so we collaborated through shared tools and written exchanges rather than in a single classroom. In nearly every course, I wrote discussion posts and responded to classmates' work, offering specific feedback and building on their ideas. In my software testing, client/server development, and full-stack development courses, as well as this capstone, I managed my work in GitHub and added instructors as repository collaborators so they could review my code directly. My recorded code review for this capstone walks through all three artifacts as a developer would present them to teammates before changing shared code. Outside of school, I work as a Geek Squad agent, where solving customer problems depends on coordinating with coworkers, and my years in claims required constant coordination with policyholders, repair professionals, and other adjusters to reach fair outcomes. These experiences taught me that good collaboration means clear documentation, respect for others' time, and work that someone else can pick up and understand.

Communication has always been central to my work. As a claims adjuster, I regularly explained technical and financial findings to people without that background, often during stressful situations, and being bilingual in English and Spanish helped me reach more of them. I carried that skill into my coursework. In my client/server development course, I learned that strong documentation means showing the exact commands someone needs to run, not just describing them. In this capstone, I tailored each piece of communication to its audience: a video code review for technical peers, written narratives explaining the reasoning behind each enhancement, and this portfolio for employers.

The program also taught me to measure performance rather than assume it. For my capstone, I built my own AVL tree with all four rotation cases and benchmarked it against an ordinary binary search tree. On 10,000 sorted records, the ordinary tree collapsed into a chain 10,000 levels deep, while my AVL tree stayed 14 levels deep and searched about 270 times faster. I also used Kahn's algorithm to produce a valid course order and detect circular prerequisites, which taught me to treat corrupted data as a reliability risk, not just an edge case.

Beyond algorithms, I learned to build software that others can test, maintain, and trust. In my software testing course, I wrote 69 JUnit tests that reached 100 percent code coverage across three Java services. In this capstone, I refactored an Android app to the Model-View-ViewModel pattern so its logic could be tested directly, and I added 38 unit tests to confirm it. In databases, I designed a compound MongoDB index that reduced the records examined in a search from 608 to 17, and I am currently applying full-stack skills with MongoDB, Express, Angular, and Node in my full-stack development course.

Security is my specialization and the thread that connects all of my work. In my software security course, I ran OWASP dependency-check scans to find vulnerable libraries and configured secure HTTPS connections with self-signed certificates. Outside of class, I built a home security lab with Proxmox, Security Onion, Wazuh, Suricata, and pfSense, and I validated my detection pipeline by running an Nmap scan from Kali Linux that produced more than 57 Suricata alerts. In this capstone, I added a login lockout to a mobile app and replaced its SMS alerts with private on-device notifications, removing a sensitive permission, and I found that a MongoDB server had access control turned off entirely, then secured it with least-privilege accounts and validation that blocks NoSQL injection. I am also an active member of Women in CyberSecurity (WiCYS) and hold the Google IT Support Professional Certificate.

The three artifacts in this ePortfolio bring these skills together and show secure, reliable design across the layers of a modern application. The first, an Android Inventory App from my mobile development course, demonstrates software design and engineering through an MVVM refactor, shared input validation, a login lockout, and new unit tests. The second, a C++ course advising program from my data structures and algorithms class, demonstrates algorithms and data structures through a custom AVL tree, a topological sort that catches circular data, and a measured benchmark. The third, a Python and MongoDB dashboard from my client/server development course, demonstrates databases through access control, schema validation, injection prevention, indexing, and automated testing. Together, they show how I approach any system: understand how it works, find where it can fail or be attacked, make it measurably better, and prove the result with evidence.

## Code Review

Before enhancing each artifact, I recorded a code review that walks through the original code of all three, analyzes it using a structured code review checklist, and explains the planned enhancements.

[Watch the code review video](https://drive.google.com/file/d/1SDyRudsKZPdm6fXoIBTH2bvX7DXz8jEc/view?usp=sharing)

- **Software Design and Engineering:** Inventory App (Java, Android)
- **Algorithms and Data Structures:** ABCU Advising Program (C++)
- **Databases:** Grazioso Salvare Dashboard (Python, MongoDB)

## Enhancements

| Category | Artifact | Status |
|---|---|---|
| Software Design and Engineering | Inventory App (Java, Android) | [Published](#enhancement-one-software-design-and-engineering) |
| Algorithms and Data Structures | ABCU Advising Program (C++) | [Published](#enhancement-two-algorithms-and-data-structures) |
| Databases | Grazioso Salvare Dashboard (Python, MongoDB) | [Published](#enhancement-three-databases) |

The original and enhanced code for each artifact is available in this site's [GitHub repository](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io).

## Enhancement One: Software Design and Engineering

**Artifact:** Inventory App (Java, Android), originally built for my Mobile Architecture and Programming course

The original app worked, but its screens mixed the user interface, input checks, and database calls in one class, which made them hard to test or change safely. For this enhancement, I refactored the app to the Model-View-ViewModel (MVVM) pattern. The login and inventory screens each now have a ViewModel that holds the logic, runs database work off the main thread, and reports results through LiveData, so each screen only displays what its ViewModel tells it. Seeing that separation in practice showed me why MVVM is a best practice: once the logic was out of the screens, I could test it directly without running the app.

I also strengthened security and privacy. I added a login lockout that blocks an account for five minutes after five failed attempts, moved input checks into one shared validator, and made the database upgrade safe so it keeps existing user data instead of erasing it. I then replaced SMS stock alerts with notifications on the device, which removed the SEND_SMS permission and the stored phone number entirely. Alerts hide item names on the lock screen, and tapping one opens the login screen, so stock data stays behind authentication. This was a deliberate trade-off: notifications reach only the device running the app, so alerting managers on other devices would require a server with push notifications, which I identified as a future enhancement.

Feedback on my first version of this enhancement highlighted the value of MVVM and unit testing, so for the final version I extended MVVM to the inventory screen and added 17 more tests. In total, I wrote 38 new unit tests covering the validator, both ViewModels, the lockout rules, and the stock alert decisions.

This enhancement demonstrates my ability to design maintainable software, apply a security mindset to authentication and permissions, evaluate design trade-offs, and verify my work through testing.

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-one-software-design/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-one-software-design/original)
- [Read the full narrative (Word document)](narratives/Enhancement_One_Narrative.docx)
  
## Enhancement Two: Algorithms and Data Structures

**Artifact:** ABCU Advising Program (C++), originally built for my Data Structures and Algorithms course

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

Feedback on my first version of this enhancement suggested adding a table of benchmark results to show the improvement clearly, so I reran the benchmark in a Release build and added the results table above.

This enhancement demonstrates my ability to design and evaluate data structures, measure performance instead of assuming it, and treat bad input data as a reliability and security concern.

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-two-algorithms/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-two-algorithms/original)
- [Read the full narrative (Word document)](narratives/Enhancement_Two_Narrative.docx)

## Enhancement Three: Databases

**Artifact:** Grazioso Salvare Dashboard (Python, MongoDB), originally built for my Client/Server Development course

The original dashboard worked, but its database layer had serious gaps. The notebook stored the database password in plain text, the CRUD module passed any query straight to MongoDB, the collection had no rules for what a valid record looks like, and the server itself had access control turned off, so anyone on the machine could read, change, or delete every record without a password.

For this enhancement, I enabled access control and created least-privilege accounts, so the dashboard now logs in with a read-only role that can only search the animals collection. I moved the credentials out of the code into a private settings file, added allow-list validation that blocks NoSQL injection operators such as $where, and added a JSON Schema validator after profiling the data, which revealed 18 numeric names, 36 whole-number ages, and one impossible negative age. I also added a compound index and moved the pie chart's breed counting into a server-side aggregation pipeline. Twenty-four automated tests confirmed every change against the live database.

The compound index made each rescue search examine only the records it returns:

| Rescue filter | Records returned | Examined before | Examined after |
|---|---|---|---|
| Water | 17 | 608 | 17 |
| Mountain | 5 | 47 | 5 |
| Disaster | 4 | 36 | 4 |

The biggest lesson was that a login in the code does not mean the database is protected. Security has to be checked at the server, not assumed from the code.

Feedback on this enhancement confirmed that it met all expectations with no changes requested. Applying the lesson from my algorithms feedback, I presented the index results as a before-and-after table so the improvement is easy to see.

This enhancement demonstrates my ability to secure a database with least privilege, validate untrusted input, design indexes based on measured results, and verify my work through testing.

*The password in the original notebook has been redacted for this public repository.*

- [View the enhanced code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-three-databases/enhanced)
- [View the original code](https://github.com/sabrinavsimmons/sabrinavsimmons.github.io/tree/main/enhancement-three-databases/original)
- [Read the full narrative (Word document)](narratives/Enhancement_Three_Narrative.docx)

## Course Outcomes

Each enhancement was planned around the five Computer Science program outcomes. The table below shows where each outcome is demonstrated in this ePortfolio.

| Course Outcome | Where It Is Demonstrated |
|---|---|
| **1. Collaborative environments:** Employ strategies for building collaborative environments that enable diverse audiences to support organizational decision making | [Code Review](#code-review) video walking through all three artifacts, documented code with clear comments, and a README with step-by-step run instructions so another developer can build and test each project |
| **2. Professional communication:** Design, develop, and deliver professional-quality oral, written, and visual communications | Code review video, three enhancement narratives, the [Professional Self-Assessment](#professional-self-assessment), results tables written for both technical and non-technical readers, and a site checked with the WAVE accessibility tool |
| **3. Design and evaluate computing solutions:** Use algorithmic principles and computer science practices while managing design trade-offs | [Enhancement Two](#enhancement-two-algorithms-and-data-structures) AVL tree benchmark against a plain BST and std::map, Kahn's algorithm for prerequisite cycle detection, the notifications versus SMS trade-off in [Enhancement One](#enhancement-one-software-design-and-engineering), and the moderate validation level in [Enhancement Three](#enhancement-three-databases) |
| **4. Innovative techniques, skills, and tools:** Use well-founded techniques and tools to implement solutions that deliver value | MVVM with ViewModel and LiveData, automated unit tests in Java and Python, a MongoDB compound index measured with explain, and aggregation pipelines |
| **5. Security mindset:** Anticipate adversarial exploits and software vulnerabilities to protect data and resources | Account lockout, removal of the SEND_SMS permission, private lock screen notifications, MongoDB access control with a least privilege read only role, query allow lists that block NoSQL injection, credentials kept out of source code, and redaction of a password found in the original notebook |

## Contact
- [GitHub](https://github.com/sabrinavsimmons)
- [LinkedIn](https://www.linkedin.com/in/sabrina-simmons-830095a1)
