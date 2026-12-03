# Smart Learning Management System

A Java 17 / Spring Boot REST API for managing courses, lessons, learner enrollments, lesson progress, quizzes, and AI-assisted study questions. It uses object-oriented domain models, Spring Data JPA, and MySQL.

## Requirements

- Java 17 or newer
- Maven 3.9+
- Docker (for the local MySQL setup below), or MySQL 8+
- An OpenAI-compatible API key for AI tutoring (optional; all other LMS features work without it)

## Run locally

From the repository root, start a local MySQL container and then the application.
Choose a local database password and replace the placeholder; no host `mysql`
client is required. Keep these commands in the same terminal session. If the
container already exists, use the password it was originally created with;
setting `DB_PASSWORD` does not change an existing container's password.
Hibernate creates the tables on startup.

```bash
export DB_PASSWORD='your-local-password'
: "${DB_PASSWORD:?Set DB_PASSWORD to the MySQL root password}"
if docker container inspect smart-lms-mysql >/dev/null 2>&1; then
  docker start smart-lms-mysql
else
  docker run --name smart-lms-mysql \
    -e MYSQL_ROOT_PASSWORD="$DB_PASSWORD" \
    -e MYSQL_DATABASE=smart_lms \
    -p 3306:3306 \
    -d mysql:8.0
fi
until docker exec smart-lms-mysql mysqladmin ping -h localhost --silent >/dev/null 2>&1; do sleep 2; done
export DB_URL='jdbc:mysql://localhost:3306/smart_lms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export DB_USERNAME='root'
export AI_API_KEY='your-provider-api-key' # optional
mvn -f lms/pom.xml spring-boot:run
```

The application listens on `http://localhost:8080`. Hibernate creates and updates tables on startup. Override `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for other MySQL installations. Never commit API keys or database passwords; the AI key is read from `AI_API_KEY`. For an OpenAI-compatible provider, `AI_API_URL` and `AI_MODEL` can also be set.

## API overview

Requests and responses use JSON. Validation errors return HTTP 400; missing resources return HTTP 404; duplicate or disallowed operations return HTTP 409.

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/courses` | Create a course (`title`, `description`, `instructor`) |
| `GET` | `/api/courses` | List courses and lesson summaries |
| `GET` | `/api/courses/{courseId}` | Get a course |
| `POST` | `/api/courses/{courseId}/lessons` | Add a lesson (`title`, `content`, `position`) |
| `GET` | `/api/lessons/{lessonId}` | Get lesson content |
| `POST` | `/api/enrollments` | Enroll a learner (`studentEmail`, `courseId`) |
| `GET` | `/api/enrollments/{enrollmentId}` | View learner progress |
| `POST` | `/api/enrollments/{enrollmentId}/lessons/{lessonId}/complete` | Mark a lesson complete |
| `POST` | `/api/lessons/{lessonId}/quizzes` | Create a quiz and its multiple-choice questions |
| `GET` | `/api/quizzes/{quizId}` | Get quiz questions and choices (not answer keys) |
| `POST` | `/api/quizzes/{quizId}/attempts` | Submit answers and receive a score |
| `POST` | `/api/ai/tutor` | Ask the AI tutor a question |

Example quiz creation:

```json
{
  "title": "Java basics",
  "questions": [
    {
      "prompt": "Which keyword declares a class in Java?",
      "options": ["class", "function", "struct"],
      "correctAnswer": "class"
    }
  ]
}
```

Submit an attempt with `{"enrollmentId": 1, "answers": {"1": "class"}}`; answer-map keys are question IDs returned by the quiz endpoint. Ask the AI tutor with `{"studentEmail":"learner@example.com","courseId":1,"question":"Can you explain this lesson?"}`. A course-specific tutor requires an enrollment in that course. Without `AI_API_KEY`, this endpoint returns HTTP 503.

## Security note

This starter MVP does not implement user authentication, authorization, or rate limiting. Email addresses currently identify learners and are not proof of identity. Add authenticated user accounts and role-based access controls before exposing it beyond a trusted development environment.
