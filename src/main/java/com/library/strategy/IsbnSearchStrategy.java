package com.library.strategy;

import com.library.entity.Book;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class IsbnSearchStrategy implements SearchStrategy {

    @Override
    public List<Book> search(Collection<Book> books, String keyword) {
        List<Book> matches = new ArrayList<>();
        if (keyword == null) {
            return matches;
        }
        for (Book book : books) {
            if (book.getIsbn() != null && book.getIsbn().equalsIgnoreCase(keyword)) {
                matches.add(book);
            }
        }
        return matches;
    }
}
