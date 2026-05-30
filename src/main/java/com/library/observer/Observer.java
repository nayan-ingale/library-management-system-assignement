package com.library.observer;

import com.library.entity.Book;

/**
 * Observer side of the Observer pattern. Implementations react when a book
 * they are interested in changes state (e.g. becomes available).
 */
public interface Observer {
    void update(Book book);
}
