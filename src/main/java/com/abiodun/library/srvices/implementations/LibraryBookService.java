package com.abiodun.library.srvices.implementations;

import com.abiodun.library.error.LibraryException;
import com.abiodun.library.models.Book;
import com.abiodun.library.repositories.BookRepository;
import com.abiodun.library.requests.CreateBookRequest;
import com.abiodun.library.requests.UpdateBookRequest;
import com.abiodun.library.responses.BookResponse;
import com.abiodun.library.srvices.abstracts.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.abiodun.library.error.ErrorMessages.INVALID_ID_PROVIDED;
import static com.abiodun.library.utils.validateUpdate;

@Service
@RequiredArgsConstructor
public class LibraryBookService implements BookService {
    private final BookRepository bookRepository;
    @Override
    public Book createBook(CreateBookRequest request) {
        Book book =  Book.builder()
                .title(request.title())
                .isbn(request.ISBN())
                .publicationYear(request.publicationYear())
                .build();
        return bookRepository.save(book);
    }

    @Override
    public Book findBook(Long bookId) {
        Optional<Book> book = bookRepository.findById(bookId);
        if(book.isPresent()) return book.get();
        throw new LibraryException(INVALID_ID_PROVIDED.getMessage());
    }

    @Override
    public BookResponse updateBook(Long bookId,UpdateBookRequest request) {
        Book book = findBook(bookId);
        validateUpdateRequest(request);
        updateBook(request, book);
        bookRepository.save(book);
        return new BookResponse(book.getTitle(),bookId, book.getIsbn(), book.getPublicationYear());
    }

    @Override
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    private void validateUpdateRequest(UpdateBookRequest request){
        validateUpdate(request.ISBN(),"ISBN");
        validateUpdate(request.title(), "Title");
        validateUpdate(request.publicationYear(), "Publication year");
    }

    private static void updateBook(UpdateBookRequest request, Book book) {
        if(request.publicationYear() != null)
            book.setPublicationYear(request.publicationYear());
        if(request.title() != null)
            book.setTitle(request.title());
        if (request.ISBN()!=null)
            book.setIsbn(request.ISBN());
    }
}
