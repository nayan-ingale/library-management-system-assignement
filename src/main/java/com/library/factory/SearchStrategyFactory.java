package com.library.factory;

import com.library.strategy.AuthorSearchStrategy;
import com.library.strategy.IsbnSearchStrategy;
import com.library.strategy.SearchStrategy;
import com.library.strategy.TitleSearchStrategy;

/**
 * Factory pattern: hands back the right SearchStrategy for a given criterion
 * so callers don't depend on concrete strategy classes.
 */
public final class SearchStrategyFactory {

    private SearchStrategyFactory() {
        // Static factory — no instances.
    }

    public static SearchStrategy getStrategy(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Search type must not be null.");
        }
        switch (type.trim().toUpperCase()) {
            case "TITLE":
                return new TitleSearchStrategy();
            case "AUTHOR":
                return new AuthorSearchStrategy();
            case "ISBN":
                return new IsbnSearchStrategy();
            default:
                throw new IllegalArgumentException("Unknown search strategy: " + type);
        }
    }
}
