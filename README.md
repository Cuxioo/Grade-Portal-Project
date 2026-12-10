
# Grade Portal

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-007396?style=flat-square)
![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat-square&logo=sqlite)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven)
![JUnit](https://img.shields.io/badge/JUnit-25A162?style=flat-square)
![Version](https://img.shields.io/badge/Version-1.0-blue?style=flat-square)

A desktop academic management application that enables students to track coursework, calculate weighted grades and GPA, and simulate hypothetical academic outcomes.

Built from scratch using Java, JavaFX, and SQLite, with an emphasis on modular architecture, data integrity, and maintainability.

## Preview

![Dashboard](docs/screenshots/dashboard.png)
![Course Page](docs/screenshots/course.png)


## Features

- Semester, course, and assignment management
- Custom weighted grading categories
- Semester and cumulative GPA calculations
- What-if grade simulations
- Persistent local data storage
- Native macOS desktop installer

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Business logic and domain models |
| JavaFX | Desktop user interface |
| SQLite | Relational database |
| JDBC | Database connectivity |
| Maven | Build and dependency management |
| JUnit | Automated testing |

## Architecture

Grade Portal implements a layered architecture to separate presentation, business logic, and data persistence.

```mermaid
flowchart TD
    UI[JavaFX UI] --> Service[Application Service Layer]
    Service --> Domain[Domain Models]
    Service --> DAO[Data Access Layer]
    DAO --> DB[(SQLite)]
```

### Database Design

```mermaid
erDiagram
    SEMESTER ||--o{ COURSE : contains
    COURSE ||--o{ GRADING_CATEGORY : defines
    GRADING_CATEGORY ||--o{ ASSIGNMENT : contains
```

## Engineering Highlights

- Layered architecture with separation of concerns.
- Relational database design with foreign key constraints and cascading deletes.
- Parameterized SQL queries through JDBC.
- Domain-level validation to enforce academic grading rules.
- Weighted grade calculations and hypothetical grade simulations.
- Automated testing using JUnit.

## Installation

Download the macOS installer from the GitHub Releases section.

## Platform Availability

MacOS: Available
Windows: Pending

## Build From Source

```bash
git clone https://github.com/Cuxioo/Grade-Portal-Project.git
cd Grade-Portal-Project
mvn clean package
mvn javafx:run
```

## Testing

```bash
mvn test
```

## Author

Developed by [Cuxioo](https://github.com/Cuxioo).
