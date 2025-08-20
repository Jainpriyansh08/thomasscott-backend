package com.thomasscott.catalogue.exception;

public class FolderNotFoundException extends RuntimeException {
    public FolderNotFoundException() {
        super("One or more folder IDs were not found.");
    }
} 