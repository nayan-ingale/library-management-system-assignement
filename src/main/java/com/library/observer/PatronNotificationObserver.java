package com.library.observer;

import com.library.entity.Book;
import com.library.entity.Patron;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

/**
 * Notifies a specific patron when a book they reserved becomes available.
 */
public class PatronNotificationObserver implements Observer {

    private static final Logger logger = LoggerUtil.getLogger(PatronNotificationObserver.class);

    private final Patron patron;

    public PatronNotificationObserver(Patron patron) {
        this.patron = patron;
    }

    @Override
    public void update(Book book) {
        logger.info("Notifying patron '{}' ({}): the book '{}' [{}] is now available.",
                patron.getName(), patron.getId(), book.getTitle(), book.getIsbn());
    }

    public Patron getPatron() {
        return patron;
    }
}
