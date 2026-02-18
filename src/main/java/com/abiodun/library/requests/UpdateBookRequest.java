package com.abiodun.library.requests;

public record UpdateBookRequest(String title, Long userId, String ISBN, String publicationYear) {
}
