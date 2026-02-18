package com.abiodun.library.controllers;

import com.abiodun.library.error.LibraryException;
import com.abiodun.library.responses.ApiResponse;
import com.abiodun.library.responses.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
public class Controllerhandler {
    @ExceptionHandler(LibraryException.class)
    public ResponseEntity<?> handleLibraryException(LibraryException exception){
        return new ResponseEntity<>(new ApiResponse<>(false, Map.of("errorMessage", exception.getMessage())), NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleLibraryException(Exception exception){
        return new ResponseEntity<>(new ApiResponse<>(false, Map.of("errorMessage", "Something went wrong")), INTERNAL_SERVER_ERROR);
    }
}
