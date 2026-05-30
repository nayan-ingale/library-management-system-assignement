package com.library.strategy;

import com.library.entity.Book;
import com.library.entity.Patron;

import java.util.Collection;
import java.util.List;

/**
 * Strategy pattern: defines how book recommendations are produced for a patron.
 * Swapping the algorithm (author-based, genre-based, collaborative, ...) does
 * not require changes to RecommendationService.
 */
public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, Collection<Book> catalog);
}
