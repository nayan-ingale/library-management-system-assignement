package com.library.service;

import com.library.entity.Book;
import com.library.entity.Patron;
import com.library.entity.Reservation;
import com.library.enums.ReservationStatus;
import com.library.observer.Observer;
import com.library.observer.PatronNotificationObserver;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

/**
 * Manages the waiting list for borrowed books. Reservations are served FIFO
 * (Queue per ISBN) and the next patron is notified via the Observer pattern
 * when a book is returned.
 */
public class ReservationService {

    private static final Logger logger = LoggerUtil.getLogger(ReservationService.class);

    private final Map<String, Queue<Reservation>> reservationsByIsbn = new HashMap<>();
    private final Map<String, Reservation> reservationsById = new HashMap<>();
    private int idSequence = 0;

    public Reservation reserveBook(Patron patron, Book book) {
        if (patron == null || book == null) {
            throw new IllegalArgumentException("Patron and book must not be null.");
        }

        String reservationId = "RES-" + (++idSequence);
        Reservation reservation = new Reservation(reservationId, book, patron, LocalDate.now());

        reservationsByIsbn
                .computeIfAbsent(book.getIsbn(), k -> new LinkedList<>())
                .add(reservation);
        reservationsById.put(reservationId, reservation);

        logger.info("Reservation {} created: patron {} on book {}",
                reservationId, patron.getId(), book.getIsbn());
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = reservationsById.get(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("No reservation found with ID: " + reservationId);
        }
        reservation.setStatus(ReservationStatus.CANCELLED);

        Queue<Reservation> queue = reservationsByIsbn.get(reservation.getBook().getIsbn());
        if (queue != null) {
            queue.remove(reservation);
        }
        logger.info("Reservation {} cancelled", reservationId);
    }

    public boolean hasReservations(Book book) {
        Queue<Reservation> queue = reservationsByIsbn.get(book.getIsbn());
        return queue != null && !queue.isEmpty();
    }

    /**
     * Notifies the next pending patron in line for this book and marks their
     * reservation fulfilled. Returns the fulfilled reservation, if any.
     */
    public Optional<Reservation> notifyNextPatron(Book book) {
        Queue<Reservation> queue = reservationsByIsbn.get(book.getIsbn());
        if (queue == null) {
            return Optional.empty();
        }

        Reservation next = null;
        while (!queue.isEmpty()) {
            Reservation candidate = queue.poll();
            if (candidate.getStatus() == ReservationStatus.PENDING) {
                next = candidate;
                break;
            }
        }

        if (next == null) {
            logger.info("No pending reservations for book {}", book.getIsbn());
            return Optional.empty();
        }

        next.setStatus(ReservationStatus.FULFILLED);

        // Observer pattern: register the waiting patron, fire the notification,
        // then detach so the book doesn't keep a stale observer.
        Observer observer = new PatronNotificationObserver(next.getPatron());
        book.addObserver(observer);
        book.notifyObservers();
        book.removeObserver(observer);

        logger.info("Fulfilled reservation {} for book {}", next.getReservationId(), book.getIsbn());
        return Optional.of(next);
    }
}
