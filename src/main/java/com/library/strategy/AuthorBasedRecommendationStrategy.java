package com.library.strategy;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Patron;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Recommends books written by the patron's most-borrowed authors, excluding
 * books the patron has already borrowed.
 *
 * Algorithm:
 *   1. Read the patron's borrowing history.
 *   2. Count how often each author appears (favourite authors).
 *   3. Recommend other catalog books by those authors, most-favoured first.
 *   4. Exclude books already borrowed (deduped via a Set).
 */
public class AuthorBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron, Collection<Book> catalog) {
        if (patron == null || catalog == null) {
            return new ArrayList<>();
        }

        Map<String, Integer> authorFrequency = new HashMap<>();
        Set<String> alreadyBorrowedIsbns = new HashSet<>();

        for (BorrowRecord record : patron.getBorrowingHistory()) {
            Book book = record.getBook();
            if (book.getAuthor() != null) {
                authorFrequency.merge(book.getAuthor(), 1, Integer::sum);
            }
            alreadyBorrowedIsbns.add(book.getIsbn());
        }

        // Favourite authors, most-borrowed first.
        List<String> favouriteAuthors = authorFrequency.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // LinkedHashSet keeps recommendation order while avoiding duplicates.
        Set<Book> recommendations = new LinkedHashSet<>();
        for (String author : favouriteAuthors) {
            for (Book book : catalog) {
                if (author.equalsIgnoreCase(book.getAuthor())
                        && !alreadyBorrowedIsbns.contains(book.getIsbn())) {
                    recommendations.add(book);
                }
            }
        }

        return new ArrayList<>(recommendations);
    }
}
