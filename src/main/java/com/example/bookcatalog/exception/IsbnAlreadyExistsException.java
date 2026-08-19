package com.example.bookcatalog.exception;

public class IsbnAlreadyExistsException extends RuntimeException {

    public IsbnAlreadyExistsException(String isbn) {
        super("ISBN already exists: " + isbn);
    }
}
