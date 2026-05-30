# Library Management System

A console-based **Library Management System** in Java, built to demonstrate Object-Oriented design,
SOLID principles, and the **Strategy**, **Observer**, and **Factory** design patterns.

> Persistence, databases, and external APIs are intentionally out of scope — the focus is OOP and design.

---

## Features

### Core
- **Book management** — add, remove, update, and search books (by title, author, or ISBN).
- **Patron management** — add/remove/update patrons and track their borrowing history.
- **Lending** — checkout and return books with full validation.
- **Inventory** — track available vs. borrowed/reserved books.

### Extensions
- **Multi-branch support** — multiple branches and transfer of books between them.
- **Reservation system** — FIFO waiting list; the next patron is **notified** (Observer pattern) when a reserved book is returned.
- **Recommendations** — suggests books by the patron's most-borrowed authors, excluding already-read titles.

---

## Tech Stack

| Concern | Choice |
|---|---|
| Language | Java 17 |
| Build | Maven |
| Logging | SLF4J + Logback |
| Collections | `Map`, `List`, `Queue`, `Set` |

---

## Build & Run

```bash
# Compile
mvn clean compile

# Run the end-to-end demo (Main.java)
mvn exec:java
```

`Main` walks through the full flow: add books & patrons → search → borrow → reserve → return (triggers notification) → recommend → transfer between branches.

---

## Project Structure

```text
src/main/java/com/library
├── entity        # Domain objects (nouns)
│   ├── Book, Patron, BorrowRecord, Reservation, Branch, Library
├── enums         # BookStatus, ReservationStatus
├── service       # Business operations (verbs)
│   ├── BookService, PatronService, BorrowingService
│   ├── ReservationService, BranchService, RecommendationService
├── strategy      # Strategy pattern (search + recommendation)
│   ├── SearchStrategy (+ Title/Author/Isbn), RecommendationStrategy
├── observer      # Observer pattern
│   ├── Subject, Observer, PatronNotificationObserver
├── factory       # Factory pattern
│   └── SearchStrategyFactory
├── exception     # Domain exceptions
│   ├── BookNotFoundException, PatronNotFoundException, BookUnavailableException
├── util          # LoggerUtil (SLF4J facade)
└── Main.java     # Demo entry point
```

---

## Class Diagram

```mermaid
classDiagram
    direction LR

    class Book {
        -String isbn
        -String title
        -String author
        -int publicationYear
        -BookStatus status
        +notifyObservers()
    }
    class Patron {
        -String id
        -String name
        -String email
        +addBorrowRecord(BorrowRecord)
        +getBorrowingHistory() List~BorrowRecord~
    }
    class BorrowRecord {
        -LocalDate borrowDate
        -LocalDate returnDate
        +markReturned()
    }
    class Reservation {
        -String reservationId
        -LocalDate reservationDate
        -ReservationStatus status
    }
    class Branch {
        -String branchId
        -String branchName
    }
    class Library {
        -String libraryId
        -String libraryName
    }
    class BookStatus {
        <<enumeration>>
        AVAILABLE
        BORROWED
        RESERVED
    }
    class ReservationStatus {
        <<enumeration>>
        PENDING
        FULFILLED
        CANCELLED
    }

    class Subject {
        <<interface>>
        +addObserver(Observer)
        +removeObserver(Observer)
        +notifyObservers()
    }
    class Observer {
        <<interface>>
        +update(Book)
    }
    class PatronNotificationObserver

    class SearchStrategy {
        <<interface>>
        +search(books, keyword) List~Book~
    }
    class TitleSearchStrategy
    class AuthorSearchStrategy
    class IsbnSearchStrategy
    class RecommendationStrategy {
        <<interface>>
        +recommend(patron, catalog) List~Book~
    }
    class AuthorBasedRecommendationStrategy
    class SearchStrategyFactory {
        +getStrategy(type)$ SearchStrategy
    }

    class BookService
    class PatronService
    class BorrowingService
    class ReservationService
    class BranchService
    class RecommendationService

    %% Domain relationships
    Library "1" o-- "*" Branch : contains
    Branch "1" o-- "*" Book : stocks
    Patron "1" o-- "*" BorrowRecord : history
    BorrowRecord --> Book
    BorrowRecord --> Patron
    Reservation --> Book
    Reservation --> Patron
    Book --> BookStatus
    Reservation --> ReservationStatus

    %% Observer pattern
    Subject <|.. Book
    Observer <|.. PatronNotificationObserver
    PatronNotificationObserver --> Patron

    %% Strategy pattern
    SearchStrategy <|.. TitleSearchStrategy
    SearchStrategy <|.. AuthorSearchStrategy
    SearchStrategy <|.. IsbnSearchStrategy
    RecommendationStrategy <|.. AuthorBasedRecommendationStrategy

    %% Factory pattern
    SearchStrategyFactory ..> SearchStrategy : creates

    %% Service dependencies
    BookService o-- Book
    PatronService o-- Patron
    BorrowingService --> BookService
    BorrowingService --> PatronService
    BorrowingService --> ReservationService
    ReservationService --> Reservation
    ReservationService ..> PatronNotificationObserver : notifies via
    BranchService --> Library
    RecommendationService --> RecommendationStrategy
    BookService ..> SearchStrategy : uses
```

---

## Design Patterns

| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `SearchStrategy` (Title/Author/Isbn), `RecommendationStrategy` | Swap search/recommendation algorithms without touching callers (Open/Closed). |
| **Observer** | `Subject` (`Book`) → `Observer` (`PatronNotificationObserver`) | Notify the next patron when a reserved book becomes available. |
| **Factory** | `SearchStrategyFactory.getStrategy("AUTHOR")` | Create the right search strategy from a string criterion. |

## SOLID

- **S** — entities (nouns) vs. services (verbs); one responsibility each.
- **O** — new search/recommendation strategies require no edits to existing code.
- **L** — any `SearchStrategy` / `Observer` implementation is interchangeable.
- **I** — small, focused interfaces (`SearchStrategy`, `Observer`, `Subject`).
- **D** — `BorrowingService` depends on the `BookService`/`PatronService`/`ReservationService` abstractions.

---

## Sample Output

```text
=== Alice returns 'Clean Code' -> next patron notified ===
INFO  BorrowingService - Book returned: ISBN-001 by patron P-001
INFO  PatronNotificationObserver - Notifying patron 'Bob' (P-002): the book 'Clean Code' [ISBN-001] is now available.
INFO  ReservationService - Fulfilled reservation RES-1 for book ISBN-001

=== Recommendations for Alice ===
  - 'Clean Architecture' by Robert C. Martin (2017) [ISBN ISBN-002, AVAILABLE]
```
