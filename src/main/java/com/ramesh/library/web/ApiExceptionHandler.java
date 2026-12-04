package com.ramesh.library.web;

import com.ramesh.library.service.LibraryException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Turns library rule violations into a clean 400 response: {"error": "..."} */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(LibraryException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleLibraryRule(LibraryException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadJson(HttpMessageNotReadableException e) {
        return Map.of("error", "Invalid request. Please check the values you entered.");
    }
}
