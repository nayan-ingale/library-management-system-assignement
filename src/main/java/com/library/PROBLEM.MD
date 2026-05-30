# Library Management System

## Problem Statement

### Background

You are tasked with designing and implementing a Library Management System in Java. This system will help librarians manage books, patrons, and lending processes efficiently. Your solution should demonstrate your understanding of Object-Oriented Programming (OOP), SOLID principles, and relevant design patterns.

**Note:** This assignment focuses on demonstrating your understanding of Java and OOP concepts. Persistence, databases, and external APIs are intentionally excluded.

---

## Core Requirements

### Book Management

* Implement a Book class with attributes such as:

  * title
  * author
  * ISBN
  * publication year
* Add, remove, and update books in inventory
* Search books by:

  * title
  * author
  * ISBN

### Patron Management

* Design a Patron class to represent library members
* Add and update patrons
* Track patron borrowing history

### Lending Process

* Checkout books
* Return books

### Inventory Management

* Track:

  * Available books
  * Borrowed books

---

## Optional Extensions

### Multi-Branch Support

* Support multiple library branches
* Transfer books between branches

### Reservation System

* Allow reservations on borrowed books
* Notify patrons when books become available

### Recommendation System

* Recommend books based on borrowing history
* Use appropriate data structures and algorithms

---

## Technical Requirements

* OOP Principles

  * Encapsulation
  * Inheritance
  * Polymorphism
  * Abstraction

* SOLID Principles

* Design Patterns

  * Strategy Pattern
  * Observer Pattern
  * Factory Pattern (Optional)

* Java Collections

  * List
  * Map
  * Queue
  * Set

* Logging Framework

  * SLF4J
  * Logback

---

# Solution Design

## Design Philosophy

Separate:

### Entities (Nouns)

Represent business objects.

### Services (Actions)

Represent business operations.

This keeps the design aligned with SRP (Single Responsibility Principle).

---

# Project Structure

```text
src/main/java/com/library

├── entity
│   ├── Book.java
│   ├── Patron.java
│   ├── BorrowRecord.java
│   ├── Library.java
│   ├── Branch.java
│   └── Reservation.java
│
├── enums
│   ├── BookStatus.java
│   └── ReservationStatus.java
│
├── service
│   ├── BookService.java
│   ├── PatronService.java
│   ├── BorrowingService.java
│   ├── ReservationService.java
│   ├── BranchService.java
│   └── RecommendationService.java
│
├── strategy
│   ├── SearchStrategy.java
│   ├── TitleSearchStrategy.java
│   ├── AuthorSearchStrategy.java
│   ├── IsbnSearchStrategy.java
│   └── RecommendationStrategy.java
│
├── observer
│   ├── Observer.java
│   ├── Subject.java
│   └── PatronNotificationObserver.java
│
├── factory
│   └── SearchStrategyFactory.java
│
├── exception
│   ├── BookNotFoundException.java
│   ├── PatronNotFoundException.java
│   └── BookUnavailableException.java
│
├── util
│   └── LoggerUtil.java
│
└── Main.java
```

---

# Core Domain Model

## Book

Represents a physical book.

```text
Book
├── isbn
├── title
├── author
├── publicationYear
└── status
```

Status:

```java
AVAILABLE
BORROWED
RESERVED
```

---

## Patron

Represents a library member.

```text
Patron
├── patronId
├── name
├── email
└── borrowingHistory
```

---

## BorrowRecord

Tracks lending history.

```text
BorrowRecord
├── book
├── patron
├── borrowDate
└── returnDate
```

---

## Reservation

Tracks waiting list.

```text
Reservation
├── reservationId
├── book
├── patron
├── reservationDate
└── status
```

---

## Branch

Represents a physical branch.

```text
Branch
├── branchId
├── branchName
└── inventory
```

---

## Library

Represents the organization.

```text
Library
├── libraryId
├── libraryName
└── branches
```

---

# Class Diagram

```text
                           +----------------+
                           |    Library     |
                           +----------------+
                                   |
                                   |
                                   *
                           +----------------+
                           |    Branch      |
                           +----------------+
                                   |
                                   |
                                   *
                           +----------------+
                           |     Book       |
                           +----------------+

Patron
   |
   | 1
   |
   *
BorrowRecord
   |
   | *
   |
   1
Book


Patron
   |
   | 1
   |
   *
Reservation
   |
   | *
   |
   1
Book
```

---

# Service Layer

## BookService

Responsibilities:

```java
addBook()
removeBook()
updateBook()
searchBooks()
listAvailableBooks()
```

Internal Storage:

```java
Map<String, Book>
```

Key:

```java
ISBN
```

---

## PatronService

Responsibilities:

```java
addPatron()
removePatron()
updatePatron()
findPatron()
```

Storage:

```java
Map<String, Patron>
```

Key:

```java
patronId
```

---

## BorrowingService

Responsibilities:

```java
borrowBook()
returnBook()
```

Flow:

```text
Find Patron
Find Book
Validate
Create BorrowRecord
Update Book Status
Update Borrow History
```

---

## BranchService

Responsibilities:

```java
createBranch()
transferBook()
listBranchInventory()
```

---

## ReservationService

Responsibilities:

```java
reserveBook()
cancelReservation()
notifyNextPatron()
```

Storage:

```java
Queue<Reservation>
```

FIFO reservation order.

---

## RecommendationService

Responsibilities:

```java
recommendBooks()
```

Algorithm:

```text
1. Read borrowing history
2. Count favorite authors
3. Recommend books from same author
4. Exclude already borrowed books
```

---

# Design Patterns

## Strategy Pattern

Problem:

Searching books using different criteria.

Solution:

```text
SearchStrategy
      |
      +-- TitleSearchStrategy
      +-- AuthorSearchStrategy
      +-- IsbnSearchStrategy
```

Usage:

```java
bookService.search(strategy, keyword);
```

Benefits:

* Open Closed Principle
* Easily extensible

---

## Observer Pattern

Problem:

Notify patrons when reserved book becomes available.

Solution:

```text
Book (Subject)
      |
      +-- notifyObservers()

PatronNotificationObserver
      |
      +-- update()
```

Flow:

```text
Book Returned
      ↓
Reservation Queue Checked
      ↓
Notify Next Patron
```

---

## Factory Pattern (Bonus)

Problem:

Create search strategies dynamically.

Solution:

```java
SearchStrategyFactory.getStrategy("AUTHOR");
```

Returns:

```java
AuthorSearchStrategy
```

---

# SOLID Principles Applied

## S

Single Responsibility Principle

```text
BookService -> Books
PatronService -> Patrons
BorrowingService -> Lending
```

---

## O

Open Closed Principle

Add new search strategies without modifying existing code.

---

## L

Liskov Substitution Principle

Any SearchStrategy implementation can replace another.

---

## I

Interface Segregation Principle

Small focused interfaces.

```java
SearchStrategy
Observer
```

---

## D

Dependency Inversion Principle

BorrowingService depends on abstractions/services.

```java
BorrowingService
    -> BookService
    -> PatronService
```

---

# Collections Used

## Map

Fast lookup.

```java
Map<String, Book>
Map<String, Patron>
```

---

## List

History.

```java
List<BorrowRecord>
```

---

## Queue

Reservations.

```java
Queue<Reservation>
```

---

## Set

Avoid duplicate recommendations.

```java
Set<Book>
```

---

# Logging

Use SLF4J + Logback

Examples:

```java
logger.info("Book added: {}", isbn);

logger.info("Book borrowed: {}", isbn);

logger.warn("Book unavailable: {}", isbn);

logger.error("Invalid patron id: {}", patronId);
```

---

# Future Enhancements

* Fine Calculation
* Due Dates
* Email Notifications
* Persistence Layer
* Database Integration
* REST APIs
* Spring Boot Migration

---

# Application Flow

```text
Main
 |
 +--> BookService
 |
 +--> PatronService
 |
 +--> BorrowingService
 |
 +--> ReservationService
 |
 +--> RecommendationService
 |
 +--> BranchService
```

Example:

```text
Add Book
Add Patron
Borrow Book
Return Book
Reserve Book
Transfer Book
Get Recommendations
Exit
```
