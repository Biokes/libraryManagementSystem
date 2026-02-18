package com.abiodun.library.controllers;

import com.abiodun.library.error.LibraryException;
import com.abiodun.library.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
public class ControllerHandler {
    @ExceptionHandler(LibraryException.class)
    public ResponseEntity<?> handleLibraryException(LibraryException exception){
        return ResponseEntity.status(NOT_FOUND).body(new ApiResponse<>(false, Map.of("errorMessage", exception.getMessage())));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleLibraryException(Exception exception){
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse<>(false, Map.of("errorMessage", "Something went wrong")));
    }
}
