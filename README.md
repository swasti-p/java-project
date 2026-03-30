# Library Book Return Reminder System

A command-line Java application that helps manage borrowed books in a small library or reading club. It tracks borrow records, flags overdue books, and alerts when books are due soon.

---

## Problem Statement

Small libraries, classroom libraries, and informal book-sharing groups often lack a lightweight tool to track who has borrowed which book and whether it has been returned on time. Overdue books go unnoticed until someone notices the shelf gap. This tool solves that with a simple CLI application that persists data to a CSV file — no database or internet required.

---

## Features

- Add borrow records (title, author, borrower name, due date)
- Mark books as returned
- View all active borrows
- View overdue books with alert at startup
- View books due within 3 days
- Search by borrower name or book title
- Summary dashboard with counts
- View full history (including returned books)
- Data persisted to `library_data.csv` automatically

---

## Project Structure

```
library-reminder/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/library/
    │   ├── Main.java               # Entry point
    │   ├── model/Book.java         # Book entity + CSV serialisation
    │   ├── service/BookService.java # Business logic (streams, lambdas)
    │   ├── storage/FileStorage.java # File I/O (BufferedReader/Writer)
    │   └── ui/ConsoleUI.java       # Console interface (Scanner)
    └── test/java/com/library/
        ├── model/BookTest.java
        └── service/BookServiceTest.java
```

---

## Prerequisites

| Requirement | Version  |
|-------------|----------|
| Java (JDK)  | 17 or higher |
| Apache Maven | 3.8+    |

Verify your setup:

```bash
java -version
mvn -version
```

---

## Setup & Running

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/library-reminder.git
cd library-reminder
```

### 2. Build the project

```bash
mvn clean package
```

This compiles the code, runs tests, and produces `target/library-reminder.jar`.

### 3. Run the application

```bash
java -jar target/library-reminder.jar
```

The application starts in your terminal. A `library_data.csv` file is created in the same directory to store all records.

### 4. Run tests only (optional)

```bash
mvn test
```

---

## Usage

On startup, the app shows an alert if any books are overdue or due within 3 days.

```
  ⚠  ATTENTION
  ────────────────────────────────────────────────────────────
  2 book(s) are OVERDUE.
  1 book(s) are due within 3 days.
```

Use the numbered menu to navigate:

```
  MAIN MENU
  1. Add borrow record
  2. Mark book as returned
  3. View all active borrows
  4. View overdue books
  5. View books due within 3 days
  6. Search (by title or borrower)
  7. Summary dashboard
  8. View full history
  0. Exit
```

**Adding a record example:**
```
  Book title       : Clean Code
  Author           : Robert C. Martin
  Borrower name    : Riya Sharma
  Due date (YYYY-MM-DD): 2025-08-10
  ✓ Record added successfully:
    [BK001] "Clean Code" by Robert C. Martin | Borrower: Riya Sharma | Due: 2025-08-10 | Status: Active (14 day(s) left)
```

---

## Data File

Records are stored in `library_data.csv` (created automatically):

```
bookId,title,author,borrowerName,borrowDate,dueDate,returned
BK001,Clean Code,Robert C. Martin,Riya Sharma,2025-07-27,2025-08-10,false
```

You can back this file up or share it across team members.

---

## Java Concepts Demonstrated

- Object-Oriented Programming (classes, encapsulation, constructors)
- Java Collections (`ArrayList`, `List`, `Map`)
- Java Streams and Lambda Expressions (filter, map, collect)
- File I/O (`BufferedReader`, `BufferedWriter`, `Files`, `Paths`)
- `java.time` API (`LocalDate`, `ChronoUnit`)
- Exception Handling (`try-catch`, `DateTimeParseException`)
- Unit Testing with JUnit 5

---
