package com.abiodun.library.srvices.abstracts;

import com.abiodun.library.requests.CreateAuthorRequest;
import com.abiodun.library.requests.CreateBookRequest;
import com.abiodun.library.requests.UpdateBookRequest;
import com.abiodun.library.responses.AuthorResponse;
import com.abiodun.library.responses.BookResponse;
import com.abiodun.library.responses.CreateAuthorResponse;
import com.abiodun.library.responses.CreateBookResponse;

public interface LibraryService {
    CreateAuthorResponse register(CreateAuthorRequest request);

    CreateBookResponse createBook(CreateBookRequest id);

    AuthorResponse fetchAllUserBooks(Long userId);

    BookResponse getBook(Long bookId);

    BookResponse updateBook(Long id, UpdateBookRequest request);

    void deleteBook(Long id, Long authorId);
}
