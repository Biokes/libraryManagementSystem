package com.abiodun.library.srvices.abstracts;

import com.abiodun.library.models.Book;
import com.abiodun.library.requests.CreateBookRequest;
import com.abiodun.library.requests.UpdateBookRequest;
import com.abiodun.library.responses.BookResponse;

public interface BookService {
    Book createBook(CreateBookRequest request);

    Book findBook(Long bookId);

    BookResponse updateBook(Long bookId,UpdateBookRequest request);

    void deleteBook(Long id);
}
