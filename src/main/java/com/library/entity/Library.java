package com.library.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The organization that owns one or more {@link Branch}es.
 */
public class Library {
    private final String libraryId;
    private final String libraryName;
    private final Map<String, Branch> branches;

    public Library(String libraryId, String libraryName) {
        this.libraryId = libraryId;
        this.libraryName = libraryName;
        this.branches = new LinkedHashMap<>();
    }

    public String getLibraryId() {
        return libraryId;
    }

    public String getLibraryName() {
        return libraryName;
    }

    public void addBranch(Branch branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch must not be null.");
        }
        if (branches.containsKey(branch.getBranchId())) {
            throw new IllegalArgumentException("A branch with this ID already exists.");
        }
        branches.put(branch.getBranchId(), branch);
    }

    public Branch getBranch(String branchId) {
        return branches.get(branchId);
    }

    public List<Branch> getBranches() {
        return new ArrayList<>(branches.values());
    }
}
