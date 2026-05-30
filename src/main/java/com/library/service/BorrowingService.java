package com.library.service;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Patron;
import com.library.enums.BookStatus;
import com.library.exception.BookUnavailableException;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

import java.time.LocalDate;

/**
 * Coordinates the lending process. Depends on the other services through their
 * public APIs (Dependency Inversion / Single Responsibility).
 */
public class BorrowingService {

    private static final Logger logger = LoggerUtil.getLogger(BorrowingService.class);

    private final BookService bookService;
    private final PatronService patronService;
    private final ReservationService reservationService;

    public BorrowingService(BookService bookService,
                            PatronService patronService,
                            ReservationService reservationService) {
        this.bookService = bookService;
        this.patronService = patronService;
        this.reservationService = reservationService;
    }

    public BorrowRecord borrowBook(String patronId, String isbn) {
        Patron patron = patronService.getByIdOrThrow(patronId);   // throws PatronNotFoundException
        Book book = bookService.getByIsbnOrThrow(isbn);           // throws BookNotFoundException

        if (!book.isAvailable()) {
            logger.warn("Book unavailable: {} (status {})", isbn, book.getStatus());
            throw new BookUnavailableException(
                    "Book " + isbn + " is currently " + book.getStatus() + " and cannot be borrowed.");
        }

        BorrowRecord record = new BorrowRecord(book, patron, LocalDate.now());
        book.setStatus(BookStatus.BORROWED);
        patron.addBorrowRecord(record);

        logger.info("Book borrowed: {} by patron {}", isbn, patronId);
        return record;
    }

    public void returnBook(String patronId, String isbn) {
        Patron patron = patronService.getByIdOrThrow(patronId);
        Book book = bookService.getByIsbnOrThrow(isbn);

        BorrowRecord activeRecord = findActiveBorrowRecord(patron, isbn);
        if (activeRecord == null) {
            throw new IllegalStateException(
                    "Patron " + patronId + " has no active borrow record for book " + isbn);
        }

        activeRecord.markReturned();
        logger.info("Book returned: {} by patron {}", isbn, patronId);

        // Observer pattern: if someone reserved this book, hold it for and notify
        // the next patron in line; otherwise it goes back to the available pool.
        if (reservationService != null && reservationService.hasReservations(book)) {
            book.setStatus(BookStatus.RESERVED);
            reservationService.notifyNextPatron(book);
        } else {
            book.setStatus(BookStatus.AVAILABLE);
        }
    }

    private BorrowRecord findActiveBorrowRecord(Patron patron, String isbn) {
        for (BorrowRecord record : patron.getBorrowingHistory()) {
            if (record.getBook().getIsbn().equals(isbn) && record.getReturnDate() == null) {
                return record;
            }
        }
        return null;
    }
}
