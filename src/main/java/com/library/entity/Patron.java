package com.library.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patron {
    private final String id;
    private String name;
    private String email;
    private final List<BorrowRecord> borrowingHistory;

    public Patron(
            String id,
            String name,
            String email
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.borrowingHistory = new ArrayList<>();
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Read-only view of borrowing history — mutate via {@link #addBorrowRecord}. */
    public List<BorrowRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    public void addBorrowRecord(BorrowRecord record) {
        if (record != null) {
            borrowingHistory.add(record);
        }
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", name, id);
    }
}
