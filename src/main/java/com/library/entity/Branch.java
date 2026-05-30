package com.library.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A physical library branch holding its own inventory of books (keyed by ISBN).
 */
public class Branch {
    private final String branchId;
    private final String branchName;
    private final Map<String, Book> inventory;

    public Branch(String branchId, String branchName) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.inventory = new HashMap<>();
    }

    public String getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void addBook(Book book) {
        if (book != null) {
            inventory.put(book.getIsbn(), book);
        }
    }

    public Book removeBook(String isbn) {
        return inventory.remove(isbn);
    }

    public boolean hasBook(String isbn) {
        return inventory.containsKey(isbn);
    }

    public Book getBook(String isbn) {
        return inventory.get(isbn);
    }

    public List<Book> getInventory() {
        return new ArrayList<>(inventory.values());
    }
}
