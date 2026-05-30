package com.library.entity;

import com.library.enums.BookStatus;
import com.library.observer.Observer;
import com.library.observer.Subject;

import java.util.ArrayList;
import java.util.List;

public class Book implements Subject {
    private final String title;
    private final String author;
    private final String isbn;
    private final int publicationYear;
    private BookStatus status;

    // Observer pattern: patrons waiting on this book register here and are
    // notified when it becomes available again.
    private final List<Observer> observers = new ArrayList<>();

    public Book(String title, String author, String isbn, int publicationYear) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
        this.status = BookStatus.AVAILABLE; // By default, the book is available
    }

    // Getters and setters
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public boolean isAvailable() {
        return this.status == BookStatus.AVAILABLE;
    }

    public void setAvailable(boolean available) {
        this.status = available ? BookStatus.AVAILABLE : BookStatus.BORROWED;
    }

    public BookStatus getStatus() {
        return this.status;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }

    // --- Subject (Observer pattern) ---
    @Override
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(this);
        }
    }

    @Override
    public String toString() {
        return String.format("'%s' by %s (%d) [ISBN %s, %s]",
                title, author, publicationYear, isbn, status);
    }
}
