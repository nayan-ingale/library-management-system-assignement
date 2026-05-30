package com.library.strategy;

import com.library.entity.Book;

import java.util.Collection;
import java.util.List;

/**
 * Strategy pattern: each implementation defines a different way to search the
 * book catalog. New criteria can be added without modifying existing code
 * (Open/Closed Principle).
 */
public interface SearchStrategy {
    List<Book> search(Collection<Book> books, String keyword);
}
