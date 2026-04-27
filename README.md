# Interview Prep MM

Interview Prep MM is a Java application designed to help users practice interview-style and course-related questions in an organized system. Users can browse questions, submit solutions, comment on posts, vote on content, bookmark questions, and track progress over time. The project uses object-oriented design patterns and JSON-based data persistence to manage users and questions.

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

The purpose of this project is to provide a structured interview preparation platform where users can:

- create and solve practice questions
- submit and review solutions
- comment on questions and solutions
- vote on questions, solutions, and comments
- track activity streaks and progress goals

This project was developed as part of a software engineering course and demonstrates object-oriented analysis, design, persistence, and testing.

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

The project uses a layered object-oriented design centered around the `Facade` class.

### Main Classes

- `Facade`  
  Provides a simplified interface for interacting with the system. Handles login, registration, searching, submitting solutions, voting, bookmarking, question management, and admin actions.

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

This project includes an updated UML diagram based on the final implementation.

Patterns used include:

- **Facade Pattern**  
  Used in `Facade` to simplify interactions with the model layer.

- **Singleton Pattern**  
  Used in `Facade`, `UserList`, and `QuestionList` to ensure one shared instance.

- **Interface-Based Design**  
  Used with `Votable` to support common voting behavior across multiple classes.
