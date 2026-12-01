# AI-Based Smart Learning Management System

Console application built with Java 17+, MySQL 8 and the Gemini API.

## Features
| Instructor | Student |
|---|---|
| Create courses and lessons | Enroll and read lessons |
| AI lesson drafts (approve before saving) | AI lesson summaries |
| AI quiz generation (preview before saving) | AI tutor for questions on a lesson |
| View student progress | Auto-graded quizzes with AI feedback |
| | Progress tracking and AI study plan |

## Setup
You need JDK 17+, Maven, MySQL 8 and a Gemini API key (https://aistudio.google.com/apikey).

1. Create the tables:

       mysql -u root -p < sql/schema.sql

   (In Windows PowerShell, open `mysql -u root -p` and run `source sql/schema.sql`.)

2. Create a database user (in the mysql shell):

       CREATE USER 'lms_user'@'localhost' IDENTIFIED BY 'change_me';
       GRANT SELECT, INSERT, UPDATE, DELETE ON smart_lms.* TO 'lms_user'@'localhost';

3. Copy `config.properties.example` to `config.properties` and fill in the database
   password, Gemini API key and an instructor code. Never commit this file.

4. Build and run from the project folder:

       mvn clean package
       java -jar target/smart-lms-1.0.0.jar

## First run (demo script)
1. Register as an instructor (use your instructor code).
2. Create a course, add a lesson, generate a quiz, save it, log out.
3. Register as a student, enroll, read the lesson, take the quiz, ask the tutor.
4. Log in as the instructor again and view student progress.

## Structure
    com.smartlms
      Main       wires the objects together
      config     settings (environment variables or config.properties)
      db         JDBC connections
      model      User, Student, Instructor, Course, Lesson, Quiz, Question, Progress
      dao        SQL only
      service    rules: validation, permissions, grading
      ai         AiClient interface, GeminiClient, AiTutor (prompts and parsing)
      ui         console menus

## OOP concepts (useful for a viva)
- **Abstraction:** `AiClient` interface; abstract classes `User`, `Menu`, `BaseDao`.
- **Inheritance:** `Student`/`Instructor` extend `User`; DAOs extend `BaseDao`.
- **Polymorphism:** `Menu.run()` calls the subclass's `handle()`; `getRole()` is overridden.
- **Encapsulation:** private fields; `Question` validates itself and copies its list.
- **Composition / dependency injection:** services receive their DAOs through constructors.

## Database
`users` -> `courses` -> `lessons` -> `quizzes` -> `questions`, with `enrollments`,
`lesson_progress` and `quiz_attempts` linking students to them.

## Security
PBKDF2 password hashing, parameterized SQL, API key sent in a header and kept out of
the code, ownership checks for instructors. Lesson text, student questions and course
progress are sent to Google's API, so do not put personal data in them.

## Troubleshooting
- *Cannot connect to MySQL:* check that the server is running and the credentials match.
- *Gemini HTTP 400/403:* check the API key.
- *Gemini HTTP 404:* the model name changed; set `gemini.model` to a current one.
- *Gemini HTTP 429:* you hit your quota or rate limit; wait or check your plan.

## Notes
The app uses the `generateContent` REST endpoint, which Google's docs now label legacy.
Only `ai/GeminiClient.java` needs to change to move to a newer API.

## Possible extensions
Web or JavaFX interface, admin role, edit/delete screens, file uploads, certificates.
