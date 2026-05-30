package com.library.entity;

import java.time.LocalDate;

public class BorrowRecord {
    private final Book book;
    private final Patron patron;
    private final LocalDate borrowDate;
    private LocalDate returnDate;


    public BorrowRecord(
            Book book,
            Patron patron,
            LocalDate borrowDate
    ) {
        this.book = book;
        this.patron = patron;
        this.borrowDate = borrowDate;
        this.returnDate = null; // Not returned yet
    }


    // Getters and setters
    public Book getBook() {
        return book;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void markReturned() {
        this.returnDate = LocalDate.now();
    }

}
