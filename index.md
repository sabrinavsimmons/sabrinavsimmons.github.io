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
| Algorithms and Data Structures | CS-300 ABCU Advising Program (C++) | Completed; publishing soon |
| Databases | CS-340 Grazioso Salvare Dashboard (Python, MongoDB) | Completed; publishing soon |

All enhanced code is in my [CS-499 Capstone Artifacts repository](https://github.com/sabrinavsimmons/CS-499-Capstone-Artifacts).

## Enhancement One: Software Design and Engineering

**Artifact:** Inventory App (Java, Android), originally built for CS-360 Mobile Architecture and Programming

The original app worked, but the login screen mixed the user interface, input checks, and database calls in one class, which made it hard to test or change safely. For this enhancement, I refactored the login screen to the Model-View-ViewModel (MVVM) pattern. The ViewModel now holds the login logic and reports results through LiveData, so the screen only displays what the ViewModel tells it. Seeing that separation in practice showed me why MVVM is a best practice: once the logic was out of the screen, I could test it directly without running the app.

I also strengthened security and reliability. I added a login lockout that blocks an account for five minutes after five failed attempts, moved input checks into one shared validator, and made the database upgrade safe so it keeps existing user data instead of erasing it. To confirm every change, I wrote 21 new unit tests covering the validator, the ViewModel, and the lockout rules.

This enhancement demonstrates my ability to design maintainable software, apply a security mindset to authentication, and verify my work through testing.

- [View the enhanced code](https://github.com/sabrinavsimmons/CS-499-Capstone-Artifacts/tree/main/enhancement-one-software-design)
- [View the original CS-360 project](https://github.com/sabrinavsimmons/CS-360-Mobile-Architecture-and-Programming)

## Contact
- [GitHub](https://github.com/sabrinavsimmons)
- [LinkedIn](https://www.linkedin.com/in/sabrina-simmons-830095a1)
