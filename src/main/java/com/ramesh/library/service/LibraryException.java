package com.ramesh.library.service;

/** Thrown when a library rule is broken (e.g. book already issued). */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
