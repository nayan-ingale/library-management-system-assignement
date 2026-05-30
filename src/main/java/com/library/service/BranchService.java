package com.library.service;

import com.library.entity.Book;
import com.library.entity.Branch;
import com.library.entity.Library;
import com.library.exception.BookNotFoundException;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

import java.util.List;

/**
 * Multi-branch support: create branches and move books between them.
 */
public class BranchService {

    private static final Logger logger = LoggerUtil.getLogger(BranchService.class);

    public Branch createBranch(Library library, String branchId, String branchName) {
        if (library == null) {
            throw new IllegalArgumentException("Library must not be null.");
        }
        Branch branch = new Branch(branchId, branchName);
        library.addBranch(branch);
        logger.info("Created branch '{}' ({}) in library {}", branchName, branchId, library.getLibraryId());
        return branch;
    }

    public void transferBook(Branch from, Branch to, String isbn) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Source and target branches must not be null.");
        }
        if (!from.hasBook(isbn)) {
            throw new BookNotFoundException(
                    "Book " + isbn + " is not in source branch " + from.getBranchId());
        }
        Book book = from.removeBook(isbn);
        to.addBook(book);
        logger.info("Transferred book {} from branch {} to branch {}",
                isbn, from.getBranchId(), to.getBranchId());
    }

    public List<Book> listBranchInventory(Branch branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch must not be null.");
        }
        return branch.getInventory();
    }
}
