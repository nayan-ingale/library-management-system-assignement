package com.library.service;

import com.library.entity.Book;
import com.library.exception.BookNotFoundException;
import com.library.strategy.SearchStrategy;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookService {

    private static final Logger logger = LoggerUtil.getLogger(BookService.class);

    private final Map<String, Book> books; // Keyed by ISBN

    public BookService() {
        this.books = new HashMap<>();
    }

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null.");
        }
        if (books.containsKey(book.getIsbn())) {
            throw new IllegalArgumentException("A book with this ISBN already exists.");
        }
        books.put(book.getIsbn(), book);
        logger.info("Book added: {}", book.getIsbn());
    }

    public void removeBook(String isbn) {
        if (!books.containsKey(isbn)) {
            throw new BookNotFoundException("No book found with ISBN: " + isbn);
        }
        books.remove(isbn);
        logger.info("Book removed: {}", isbn);
    }

    public void updateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null.");
        }
        if (!books.containsKey(book.getIsbn())) {
            throw new BookNotFoundException("No book found with ISBN: " + book.getIsbn());
        }
        books.put(book.getIsbn(), book);
        logger.info("Book updated: {}", book.getIsbn());
    }

    /** Lookup that throws when the book is absent — for callers that require the book. */
    public Book getByIsbnOrThrow(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new BookNotFoundException("No book found with ISBN: " + isbn);
        }
        return book;
    }

    public Optional<Book> searchByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> searchByTitle(String title) {
        List<Book> matches = new ArrayList<>();
        for (Book book : books.values()) {
            String bookTitle = book.getTitle();
            if (bookTitle != null && bookTitle.equalsIgnoreCase(title)) {
                matches.add(book);
            }
        }

        return matches;
    }

    public List<Book> searchByAuthor(String author) {
        List<Book> matches = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getAuthor() != null && book.getAuthor().equalsIgnoreCase(author)) {
                matches.add(book);
            }
        }
        return matches;
    }

    /** Strategy-pattern search — the criterion is supplied by the caller. */
    public List<Book> search(SearchStrategy strategy, String keyword) {
        if (strategy == null) {
            throw new IllegalArgumentException("Search strategy must not be null.");
        }
        return strategy.search(books.values(), keyword);
    }

    public List<Book> listAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.isAvailable()) {
                available.add(book);
            }
        }
        return available;
    }

    public List<Book> listAllBooks() {
        return new ArrayList<>(books.values());
    }
}
