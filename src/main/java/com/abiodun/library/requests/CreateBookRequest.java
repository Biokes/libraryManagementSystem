package com.abiodun.library.requests;

public record CreateBookRequest(String title, Long authorId, String publicationYear, String ISBN) {
}
