package com.library.entity;

import com.library.enums.ReservationStatus;

import java.time.LocalDate;

public class Reservation {
    private final String reservationId;
    private final Book book;
    private final Patron patron;
    private final LocalDate reservationDate;
    private ReservationStatus status;

    public Reservation(
            String reservationId,
            Book book,
            Patron patron,
            LocalDate reservationDate
    ) {
        this.reservationId = reservationId;
        this.book = book;
        this.patron = patron;
        this.reservationDate = reservationDate;
        this.status = ReservationStatus.PENDING;
    }

    // Getters and setters
    public String getReservationId() {
        return reservationId;
    }

    public Book getBook() {
        return book;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
