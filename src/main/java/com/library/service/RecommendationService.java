package com.library.service;

import com.library.entity.Book;
import com.library.entity.Patron;
import com.library.strategy.AuthorBasedRecommendationStrategy;
import com.library.strategy.RecommendationStrategy;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

import java.util.Collection;
import java.util.List;

/**
 * Produces book recommendations for a patron. The actual algorithm is supplied
 * as a {@link RecommendationStrategy} (Strategy pattern), defaulting to
 * author-based recommendations.
 */
public class RecommendationService {

    private static final Logger logger = LoggerUtil.getLogger(RecommendationService.class);

    private final RecommendationStrategy strategy;

    public RecommendationService() {
        this(new AuthorBasedRecommendationStrategy());
    }

    public RecommendationService(RecommendationStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Recommendation strategy must not be null.");
        }
        this.strategy = strategy;
    }

    public List<Book> recommendBooks(Patron patron, Collection<Book> catalog) {
        List<Book> recommendations = strategy.recommend(patron, catalog);
        logger.info("Generated {} recommendation(s) for patron {}",
                recommendations.size(), patron != null ? patron.getId() : "unknown");
        return recommendations;
    }
}
