# Interview Prep MM

Interview Prep MM is a JavaFX desktop app for practicing interview-style and course-related questions. Users can browse questions, submit solutions, comment on posts, vote, bookmark questions, and track their progress over time. Under the hood it uses object-oriented design patterns, and users and questions are saved to JSON files.

## Build, Run and Test

Requirements: JDK 21 or newer and Apache Maven 3.9+. Run every command from the repository root, because the app reads and writes `json/users.json` and `json/questions.json` relative to the working directory.

```bash
mvn compile          # build
mvn javafx:run       # launch the JavaFX app (main class com.interview_prep_mm.App)
mvn test             # run the JUnit test suite (use `mvn -o test` to work offline)
```

Notes:

- Tests read and write copies of the data under `target/test-classes/json/`; they do not touch `json/`.
- Passwords are stored as salted PBKDF2 hashes (`pbkdf2$iterations$salt$hash`). Older accounts with the previous unsalted hash are upgraded the first time they log in.
- Demo accounts used by the console demos (`Driver`, `ScenarioDriver`): `codewarrior67` / `warrior123`, `SallySparrow` / `SallyPass1!`, `JimmyBauer` / `JimmyB123!`. These are for local demos only.
- Resetting a password requires the account's current password (or an admin signed in).
- Files uploaded through the app are saved under `uploads/` and are git-ignored. Do not commit them.
- If `json/users.json` or `json/questions.json` cannot be parsed, the app refuses to load instead of overwriting it. Records that cannot be read are skipped and the original file is first copied to `<file>.skipped-<timestamp>.bak`.

## Implementation Presentation Video
https://youtu.be/7nblbT_5eB0 

## High Fidelity Prototype
https://www.figma.com/proto/hb6iD3CLS71HyIKhfw38Fj/Method-Men---High-Fidelity-Prototype?node-id=3-2&p=f&t=mHTH6o6rUpCLVmDK-0&scaling=min-zoom&content-scaling=fixed&page-id=0%3A1&starting-point-node-id=3%3A2

## Front End Implementation Video
https://youtu.be/Gs1KkqioMas

## Authors

- Jordan Chen
- Hayden Gregoire
- Dawson Prewett
- Phoenix Toon
- William West

## Project Purpose

We wanted one place to prep for interviews, where users can:

- create and solve practice questions
- submit and review solutions
- comment on questions and solutions
- vote on questions, solutions, and comments
- track activity streaks and progress goals

We built it for a software engineering course, and it covers object-oriented analysis, design, persistence, and testing.

## Features

### User Features
- User registration and login
- Account status tracking
- Bookmarking questions
- Tracking question progress
- Daily streak tracking
- Goal progress support

### Question Features
- Store question title, description, difficulty, course, and topics
- Support multiple question types
- Add tags and hints
- Mark questions as daily questions
- Add comments and solutions
- Vote on questions

### Solution Features
- Submit written solutions
- Attach code file paths
- Attach image paths
- Vote on solutions
- Comment on solutions

### Comment Features
- Add comments to questions and solutions
- Reply to comments
- Vote on comments

### Contributor and Admin Features
- Contributors can create, edit, and delete questions
- Admin users can suspend, ban, promote, demote, and manage users

### Data Persistence
- User and question data are stored in JSON files
- `DataLoader` reads saved data into the program
- `DataWriter` writes updated data back to storage

## Design Overview

The design is layered and object-oriented, and it's built around the `Facade` class.

### Main Classes

- `Facade`  
  The one simple entry point into the system. Handles login, registration, searching, submitting solutions, voting, bookmarking, question management, and admin actions.

- `User`  
  Abstract parent class for all users. Stores account information, streak data, progress, attempted questions, bookmarks, and submitted solutions.

- `Player`  
  Standard user type that can solve questions, comment, vote, and bookmark.

- `Contributor`  
  Extended user type that can create, edit, and delete questions.

- `Question`  
  Stores question data such as description, type, tags, hints, difficulty, course, topics, comments, and solutions.

- `Solution`  
  Represents a user-submitted answer to a question. Stores content, optional file references, comments, and vote totals.

- `Comment`  
  Represents a comment or reply attached to a question or solution.

- `UserList`  
  Singleton class that stores and manages all users.

- `QuestionList`  
  Singleton class that stores and manages all questions.

- `DataLoader`  
  Loads users and questions from JSON files.

- `DataWriter`  
  Saves users and questions to JSON files.

- `Votable`  
  Interface implemented by classes that support upvoting and downvoting.

## UML and Design Patterns

The repo includes an updated UML diagram that matches the final implementation.

Patterns used include:

- **Facade Pattern**  
  Used in `Facade` to simplify interactions with the model layer.

- **Singleton Pattern**  
  Used in `Facade`, `UserList`, and `QuestionList` to ensure one shared instance.

- **Interface-Based Design**  
  Used with `Votable` to support common voting behavior across multiple classes.
