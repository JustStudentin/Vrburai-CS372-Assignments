# Video Game Library Manager

**Author:** Justin Vrba  
**Course:** CS 372  
**Milestone:** Week 7 – Final Project  
**Version:** 1.0

## Project Overview

The Video Game Library Manager is a Java desktop application designed to help users organize and maintain their personal video game collections. The application allows users to store information about their games, track completion status, assign ratings, search and filter their collections, and view statistics about their gaming progress.

This project was developed incrementally throughout CS 372, beginning with a basic object-oriented collection management system and evolving into a complete JavaFX application with file persistence, input validation, automated testing, and a customized graphical user interface.

## Application Features

- Add new video games to the collection.
- View games through an interactive, sortable table.
- Edit existing video game information.
- Remove games with a confirmation prompt.
- Toggle game completion status.
- Search for games using partial, case-insensitive title matching.
- Filter games by genre, platform, and completion status.
- Combine multiple search and filtering criteria.
- Automatically generate available platform filters.
- Display dynamic collection statistics.
- Save and load the collection using a local text file.
- Validate user input and provide meaningful error messages.
- Display a customized dark-themed JavaFX interface.

## Technologies Used

- Java 21
- JavaFX 21.0.2
- Apache Maven
- JUnit 5.11.4
- CSS
- Git and GitHub
- Visual Studio Code

## System Requirements

- Java Development Kit (JDK) 21
- Apache Maven
- A graphical desktop environment compatible with JavaFX

Maven automatically manages the required JavaFX and JUnit dependencies.

## Running the Application

Open a terminal in the project directory containing `pom.xml`.

Verify that Java and Maven are installed:

```bash
java -version
mvn -version
```

Launch the graphical application:

```bash
mvn javafx:run
```

The application initially displays a sample collection of eight video games. Users can modify this collection or load a previously saved library.

## Running Automated Tests

Execute the following command from the project directory:

```bash
mvn clean test
```

The final project contains 43 automated JUnit tests.

| Test Class | Number of Tests |
|---|---:|
| VideoGameManagerTest | 24 |
| VideoGameValidatorTest | 8 |
| VideoGamePersistenceTest | 8 |
| LibraryServiceTest | 3 |
| Total | 43 |

All 43 tests passed during final development testing, with zero failures, errors, or skipped tests.

The tests cover collection management, editing, searching, filtering, sorting, statistics, input validation, file persistence, exception handling, and repository polymorphism.

Persistence tests utilize temporary directories to avoid modifying the user's actual saved library.

## Project Structure

```text
edu.uj.cs372.week7/
├── src/
│   ├── edu/uj/cs372/project/
│   │   ├── model/
│   │   │   └── VideoGame.java
│   │   ├── persistence/
│   │   │   ├── GameRepository.java
│   │   │   ├── VideoGamePersistence.java
│   │   │   └── InMemoryGameRepository.java
│   │   ├── service/
│   │   │   ├── VideoGameManager.java
│   │   │   ├── VideoGameValidator.java
│   │   │   └── LibraryService.java
│   │   └── ui/
│   │       ├── Main.java
│   │       └── VideoGameApp.java
│   └── main/resources/
│       └── styles.css
├── tests/edu/uj/cs372/project/tests/
│   ├── VideoGameManagerTest.java
│   ├── VideoGameValidatorTest.java
│   ├── VideoGamePersistenceTest.java
│   └── LibraryServiceTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Application Architecture

The application is organized into packages that separate different responsibilities.

### Model

`VideoGame` represents an individual video game and stores its identifier, title, developer, genre, platform, release year, completion status, and rating.

### Service

`VideoGameManager` manages the collection and provides operations for adding, removing, updating, searching, filtering, sorting, and calculating statistics.

`VideoGameValidator` centralizes validation rules to ensure that game information is valid before being accepted.

`LibraryService` coordinates saving and loading between the collection manager and the repository interface.

### Persistence

`GameRepository` defines the common contract for saving and loading video game collections.

`VideoGamePersistence` implements file-based storage.

`InMemoryGameRepository` provides an alternative storage implementation that stores collections temporarily in memory.

Both repository implementations demonstrate runtime polymorphism and allow the library service to operate independently of a specific storage mechanism.

### User Interface

`VideoGameApp` provides the JavaFX graphical user interface and handles user interactions through event-driven programming.

`Main` provides the original console-based entry point.

`styles.css` separates visual presentation from application behavior.

## Data Persistence

The application saves video game collections to a local file named `games.txt` in the working directory.

Each game is represented by a single line containing eight pipe-separated fields:

```text
ID|Title|Developer|Genre|Platform|ReleaseYear|Completed|Rating
```

Example:

```text
1|Final Fantasy X|Square Enix|RPG|PlayStation 2|2001|true|9.5
```

When saving, the application writes and validates data using a temporary file before replacing the existing saved file. This helps protect previously saved information if validation fails.

When loading, the application validates the saved collection before replacing the current collection. Invalid or malformed files produce an error message without replacing the existing library.

## Input Validation

The application enforces the following validation rules:

- Game identifiers must be positive.
- Required text fields cannot be empty.
- Text fields cannot contain pipe characters or line breaks.
- Release years must be between 1950 and 2100.
- Ratings must be finite numbers between 0 and 10.
- Duplicate game identifiers are not permitted within the collection.

Exceptions are handled to provide meaningful feedback and prevent invalid operations from damaging the current collection.

## Known Limitations and Future Improvements

Although the application provides the core functionality necessary for managing a personal video game collection, several improvements could be implemented in the future:

- Support for multiple saved libraries.
- Automatic saving and loading.
- Importing and exporting alternative file formats.
- Database integration.
- Customizable genres and additional game information.
- Cover artwork and game screenshots.
- Integration with external video game databases.
- Additional automated graphical user interface testing.

## GitHub Repository

https://github.com/JustStudentin/Vrburai-CS372-Assignments

The repository contains the project's development milestones and commit history throughout CS 372.