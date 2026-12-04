# Quiz Application

A Java 25 command-line quiz application that loads questions from CSV files, supports multiple question types, validates user answers, calculates weighted scores, and persists completed quiz results for later review.

Built as a portfolio project to practice **object-oriented design, layered architecture, dependency injection, polymorphism, file I/O, and unit testing** without relying on application frameworks.

## Features

- **Multiple Question Types** — Supports multiple-choice, true/false, and identification questions through a polymorphic question hierarchy.
- **CSV-Based Question Loading** — Loads question records from an external CSV file, allowing questions to be added without modifying application code.
- **Answer Validation** — Validates user input based on question type before accepting submissions.
- **Points-Based Scoring** — Supports weighted questions and calculates final percentages using `BigDecimal` with explicit rounding.
- **Quiz Session Management** — Tracks session status, timestamps, and submitted answers while preventing invalid session operations and duplicate submissions.
- **Result Persistence** — Appends completed quiz results to a CSV file, automatically creating the results directory and header when needed.
- **Unit Testing** — Tests service and repository behavior using JUnit 5, with hand-written fakes and stubs to isolate business logic from file I/O.

## Tech Stack

| Category              | Technology                 |
| --------------------- | -------------------------- |
| Language              | Java 25                    |
| Build Tool            | Maven                      |
| Testing               | JUnit 5 (Jupiter)          |
| Boilerplate Reduction | Lombok                     |
| File I/O              | Java NIO (`java.nio.file`) |
| Data Storage          | CSV                        |

## Architecture

The application follows a layered architecture that separates domain logic, business operations, data access, validation, persistence, and user interaction.

### Project Structure

```text
com.doj0/
├── Main.java
│
├── application/
│   └── QuizApplication.java
│
├── domain/
│   ├── model/
│   │   ├── Question.java
│   │   ├── MultipleChoiceQuestion.java
│   │   ├── TrueFalseQuestion.java
│   │   ├── IdentificationQuestion.java
│   │   ├── QuizSession.java
│   │   └── QuizResult.java
│   │
│   └── enums/
│       ├── QuestionType.java
│       └── QuizSessionStatus.java
│
├── repository/
│   ├── QuestionRepository.java
│   └── FileQuestionRepository.java
│
├── service/
│   ├── QuizService.java
│   ├── QuizScorerService.java
│   └── QuizResultService.java
│
├── validation/
│   └── AnswerValidator.java
│
├── writer/
│   ├── QuizResultWriter.java
│   └── FileQuizResultWriter.java
│
├── ui/
│   ├── MainMenu.java
│   └── QuizMenu.java
│
└── exception/
    └── ...
```

### Design Principles

**Polymorphism and Abstraction**

An abstract `Question` class defines a common contract for evaluating answers. Specialized question classes implement their own correctness checks, avoiding type-specific conditional logic throughout the application.

**Dependency Injection**

Dependencies are supplied through constructors and stored in `final` fields. `QuizApplication` acts as the composition root, creating concrete implementations and wiring the application's dependencies at startup.

**Repository and Writer Abstractions**

`QuestionRepository` and `QuizResultWriter` define contracts for data retrieval and persistence. Their file-based implementations handle CSV operations while keeping storage concerns separate from business logic.

**Separation of Validation and Scoring**

`AnswerValidator` handles input validation, while `QuizScorerService` calculates earned points and final percentages. This keeps answer acceptance separate from correctness evaluation.

**Quiz Session Lifecycle**

`QuizSession` manages the lifecycle of a quiz through `IN_PROGRESS` and `COMPLETED` states, tracks submitted answers and timestamps, and enforces session-related business rules.

## Application Flow

```text
Main
 │
 ▼
QuizApplication
 │
 ▼
MainMenu
 │
 ▼
QuizMenu
 │
 ▼
QuizService
 │
 ├── QuestionRepository
 │     └── FileQuestionRepository
 │           └── questions.csv
 │
 ├── AnswerValidator
 │
 ├── QuizScorerService
 │
 └── QuizResultService
       │
       └── QuizResultWriter
             └── FileQuizResultWriter
                   └── quiz-results.csv
```

## Getting Started

### Prerequisites

- JDK 25
- Maven 3.9 or later

### Build

Clone the repository and navigate to the project directory.

```bash
git clone <repository-url>
cd quiz-application
```

Compile and package the application:

```bash
mvn clean package
```

### Run

Using the Maven Exec Plugin:

```bash
mvn exec:java -Dexec.mainClass="com.doj0.Main"
```

Alternatively, run the compiled application:

```bash
java -cp target/classes com.doj0.Main
```

Run commands from the project root because question and result file paths are resolved relative to the working directory.

### Run Tests

```bash
mvn test
```

## Usage

The application presents an interactive command-line menu:

```text
=== Quiz Application ===

1) Start Quiz
2) Exit

Choose an option: 1
```

Questions are presented according to their respective types.

**Multiple Choice**

```text
Question 1: Which keyword is used to create an object in Java?

A) class
B) new
C) static
D) this

Answer: B
```

**True or False**

```text
Question 2: Java supports multiple inheritance of classes.

Answer (TRUE/FALSE): FALSE
```

**Identification**

```text
Question 3: What keyword is used to inherit a class?

Answer: extends
```

Invalid answers are rejected before submission, prompting the user to try again.

After completing the quiz, the application displays a score summary:

```text
=== Quiz Result ===

Total questions: 20
Correct answers: 14
Incorrect answers: 6
Points: 20/30
Percentage: 66.67%
```

Completed results are automatically appended to the results CSV file.

## CSV Data Formats

### Questions

Questions are stored in `questions/questions.csv`.

```csv
id,questionType,prompt,choiceA,choiceB,choiceC,choiceD,correctAnswer,points
```

| Column              | Description                                                              |
| ------------------- | ------------------------------------------------------------------------ |
| `id`                | Unique question identifier                                               |
| `questionType`      | `MULTIPLE_CHOICE`, `TRUE_FALSE`, or `IDENTIFICATION`                     |
| `prompt`            | Question text                                                            |
| `choiceA`–`choiceD` | Answer choices for multiple-choice questions                             |
| `correctAnswer`     | Correct option letter, boolean answer, or expected identification answer |
| `points`            | Points awarded for a correct answer                                      |

Adding new questions only requires appending valid records to the CSV file.

### Quiz Results

Completed quiz sessions are persisted in `results/quiz-results.csv`.

```csv
sessionId,totalQuestions,correctAnswers,incorrectAnswers,maxPoints,earnedPoints,percentage,completedAt
```

Example:

```csv
S-fae21751-...,20,14,6,30,20,66.67,2026-12-05T01:58:18.569
```

The application automatically creates the `results/` directory and CSV header when needed. Subsequent quiz results are appended to the existing file.

## Testing

The project uses JUnit 5 to verify business logic and file-based repository behavior.

**QuizServiceTest**

- Quiz session initialization and lifecycle management.
- Answer submission and validation rules.
- Duplicate answer prevention.
- Handling unknown question identifiers.
- Scoring and result persistence interactions.

Uses hand-written fakes and stubs to isolate service behavior without requiring actual file operations.

**FileQuestionRepositoryTest**

- CSV question loading.
- Expected question count and question types.
- Correct mapping of CSV records into question objects.

Run the complete test suite:

```bash
mvn test
```

## Possible Extensions

- Configurable quiz length and randomized question selection.
- Quiz history and result review functionality.
- Support for additional question types, such as multi-select and matching.
- Multiple accepted answers for identification questions.
- SQLite/JDBC persistence as an alternative to CSV storage.

## Author

**doj0**

A portfolio project focused on practicing Java fundamentals, object-oriented programming, software architecture, and testable application design.
