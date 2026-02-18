package com.abiodun.library.responses;

import java.util.List;

public record AuthorResponse(
        String name, String email,Long userId, List<BookResponse> books
){}
