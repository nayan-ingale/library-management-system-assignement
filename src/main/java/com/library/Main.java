package com.library;

import com.library.entity.Book;
import com.library.entity.Branch;
import com.library.entity.Library;
import com.library.entity.Patron;
import com.library.factory.SearchStrategyFactory;
import com.library.service.BookService;
import com.library.service.BorrowingService;
import com.library.service.BranchService;
import com.library.service.PatronService;
import com.library.service.RecommendationService;
import com.library.service.ReservationService;
import com.library.strategy.SearchStrategy;

import java.util.List;

/**
 * Demonstrates the full Library Management System flow:
 * add → search → borrow → reserve → return (with notification) → recommend → transfer.
 */
public class Main {

    public static void main(String[] args) {
        BookService bookService = new BookService();
        PatronService patronService = new PatronService();
        ReservationService reservationService = new ReservationService();
        BorrowingService borrowingService =
                new BorrowingService(bookService, patronService, reservationService);
        RecommendationService recommendationService = new RecommendationService();
        BranchService branchService = new BranchService();

        // 1. Add books to inventory
        section("Add books");
        Book cleanCode = new Book("Clean Code", "Robert C. Martin", "ISBN-001", 2008);
        Book cleanArch = new Book("Clean Architecture", "Robert C. Martin", "ISBN-002", 2017);
        Book effectiveJava = new Book("Effective Java", "Joshua Bloch", "ISBN-003", 2018);
        Book pragmatic = new Book("The Pragmatic Programmer", "Andrew Hunt", "ISBN-004", 1999);
        bookService.addBook(cleanCode);
        bookService.addBook(cleanArch);
        bookService.addBook(effectiveJava);
        bookService.addBook(pragmatic);

        // 2. Add patrons
        section("Add patrons");
        Patron alice = new Patron("P-001", "Alice", "alice@example.com");
        Patron bob = new Patron("P-002", "Bob", "bob@example.com");
        patronService.addPatron(alice);
        patronService.addPatron(bob);

        // 3. Search using the Strategy pattern (strategy chosen by the Factory)
        section("Search by author (Strategy + Factory)");
        SearchStrategy byAuthor = SearchStrategyFactory.getStrategy("AUTHOR");
        List<Book> martinBooks = bookService.search(byAuthor, "Robert C. Martin");
        martinBooks.forEach(book -> System.out.println("  - " + book));

        // 4. Borrow a book
        section("Alice borrows 'Clean Code'");
        borrowingService.borrowBook("P-001", "ISBN-001");
        System.out.println("  Available now: " + bookService.listAvailableBooks().size() + " books");

        // 5. Bob reserves the borrowed book
        section("Bob reserves 'Clean Code' (currently borrowed)");
        reservationService.reserveBook(bob, cleanCode);

        // 6. Alice returns it -> Observer pattern notifies Bob
        section("Alice returns 'Clean Code' -> next patron notified");
        borrowingService.returnBook("P-001", "ISBN-001");

        // 7. Recommendations based on Alice's borrowing history
        section("Recommendations for Alice");
        List<Book> recs = recommendationService.recommendBooks(alice, bookService.listAllBooks());
        recs.forEach(book -> System.out.println("  - " + book));

        // 8. Multi-branch support: create branches and transfer a book
        section("Branches & transfer");
        Library library = new Library("LIB-1", "City Library");
        Branch main = branchService.createBranch(library, "BR-1", "Main");
        Branch west = branchService.createBranch(library, "BR-2", "West");
        main.addBook(pragmatic);
        System.out.println("  Main inventory before: "
                + branchService.listBranchInventory(main).size());
        branchService.transferBook(main, west, "ISBN-004");
        System.out.println("  Main inventory after:  "
                + branchService.listBranchInventory(main).size());
        System.out.println("  West inventory after:  "
                + branchService.listBranchInventory(west).size());

        section("Done");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
