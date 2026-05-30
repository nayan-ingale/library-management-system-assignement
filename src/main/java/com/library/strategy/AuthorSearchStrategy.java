package com.library.strategy;

import com.library.entity.Book;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class AuthorSearchStrategy implements SearchStrategy {

    @Override
    public List<Book> search(Collection<Book> books, String keyword) {
        List<Book> matches = new ArrayList<>();
        if (keyword == null) {
            return matches;
        }
        String needle = keyword.toLowerCase();
        for (Book book : books) {
            if (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(needle)) {
                matches.add(book);
            }
        }
        return matches;
    }
}
