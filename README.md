# Library Management System (Java)

A library system built with **core Java 21**. The business rules (issue, return, fines) are written once in a
service class and used by two front ends: a **console app** and a **Spring Boot REST API with a web page**.
service class and used by two front ends: Spring Boot, featuring Web UI, REST API, file persistence and unit tests.
Data is saved to disk, so nothing is lost when the program closes.

## Features
- Web UI (Spring Boot): search, add books, register members, issue, return, overdue list
- REST API under `/api` returning JSON
- Add books and register members
- List and search books by title or author
- Issue a book (14-day loan, maximum 3 active loans per member)
- Return a book with an automatic fine (Rs. 2 per overdue day)
- View overdue books with the fine so far
- Data persisted in plain text files under `data/`

## Tech and concepts used
- Spring Boot 3.5 (REST controller, exception handler, dependency injection)
- Java 21 (records-free OOP, streams, `java.time`, text blocks, switch expressions)
- Layered design: `model` -> `repository` -> `service` -> `ui`
- Custom exception (`LibraryException`) for business rule violations
- Injectable `Clock`, so date-based logic (fines, overdue) is easy to test
- File I/O with `java.nio.file`
- Unit tests without any framework

## Project structure
```
src/main/java/com/ramesh/library/
  model/        Book, Member, Loan
  repository/   LibraryRepository (loads and saves data files)
  service/      LibraryService (all business rules), LibraryException
  ui/           Main (console menu)
  web/          LibraryApplication, LibraryController, ApiExceptionHandler (Spring Boot)
src/main/resources/static/index.html   (web page)
src/test/java/com/ramesh/library/
  LibraryServiceTest.java
```

## REST API
| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/books?search=` | List or search books |
| POST | `/api/books` | Add a book `{title, author}` |
| GET | `/api/members` | List members |
| POST | `/api/members` | Register a member `{name}` |
| POST | `/api/loans` | Issue a book `{bookId, memberId}` |
| POST | `/api/returns` | Return a book `{bookId}`, responds with the fine |
| GET | `/api/loans/overdue` | Overdue loans with fine so far |

Broken rules (for example, issuing a book that is already out) return HTTP 400 with `{"error": "..."}`.

## How to run the web version
Requires JDK 21 and Maven (or open the folder in VS Code with the Extension Pack for Java).

```bash
mvn spring-boot:run
```
Then open http://localhost:8080

## How to run the console version
Requires JDK 17 or newer.

```bash
./build.sh                                   # compiles into ./out
java -cp out com.ramesh.library.ui.Main      # start the app
java -cp out com.ramesh.library.LibraryServiceTest   # run the tests
```

## Sample session
```
1. Add book        5. Issue book
2. Add member      6. Return book
3. List books      7. Overdue books
4. Search books    8. List members
0. Exit
Choose: 5
Book id: 1
Member id: 1
Issued. Due date: 2026-12-04
```

## Possible improvements
- Replace file storage with MySQL using JDBC / Spring Data JPA
- Convert the plain-Java tests to JUnit 5
- Add login and member history

## Author
Ramesh
