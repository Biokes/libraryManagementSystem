package com.abiodun.library.srvices.implementations;

import com.abiodun.library.error.LibraryException;
import com.abiodun.library.models.Author;
import com.abiodun.library.models.Book;
import com.abiodun.library.repositories.AuthorRepository;
import com.abiodun.library.requests.CreateAuthorRequest;
import com.abiodun.library.requests.CreateBookRequest;
import com.abiodun.library.requests.UpdateBookRequest;
import com.abiodun.library.responses.AuthorResponse;
import com.abiodun.library.responses.BookResponse;
import com.abiodun.library.responses.CreateAuthorResponse;
import com.abiodun.library.responses.CreateBookResponse;
import com.abiodun.library.srvices.abstracts.LibraryService;
import com.abiodun.library.srvices.abstracts.BookService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.abiodun.library.error.ErrorMessages.*;
import static com.abiodun.library.utils.validate;
import static com.abiodun.library.utils.validateEmail;

@Service
@AllArgsConstructor
public class LibraryLibraryService implements LibraryService {
    private final AuthorRepository authorRepository;
    private final BookService bookService;
    @Override
    @Transactional
    public CreateAuthorResponse register(CreateAuthorRequest request) {
        validateEmail(request.email());
        validate(request.name(), "Name");
        Author author = new Author();
        author.setName(request.name());
        author.setEmail(request.email());
        author = authorRepository.save(author);
        return new CreateAuthorResponse(author.getId(),author.getName(), author.getEmail());
    }

    @Override
    @Transactional
    public CreateBookResponse createBook(CreateBookRequest request) {
        Optional<Author> author = validateBookCreation(request);
        Book book = bookService.createBook(request);
        book.setAuthor(author.get());
        author.get().getBooks().add(book);
        return new CreateBookResponse(book.getId(),book.getTitle(),book.getIsbn(),book.getPublicationYear());
    }

    @Override
    public AuthorResponse fetchAllUserBooks(Long userId) {
        Optional<Author> author = getAuthor(userId);
        var foundAuthor = author.get();
        return getAuthorResponse(foundAuthor, author);
    }

    private Optional<Author> getAuthor(Long userId) {
        Optional <Author> author = authorRepository.findById(userId);
        if (author.isEmpty()) throw new LibraryException(INVALID_ID_PROVIDED.getMessage());
        return author;
    }

    @Override
    public BookResponse getBook(Long bookId) {
        Book bookFound = bookService.findBook(bookId);
        return new BookResponse(bookFound.getTitle(),bookFound.getId(), bookFound.getIsbn(), bookFound.getPublicationYear());
    }

    @Override
    public BookResponse updateBook(Long bookId, UpdateBookRequest request) {
        Optional<Author> author = getAuthor(request.userId());
        return bookService.updateBook(bookId,request);
    }

    @Override
    public void deleteBook(Long id, Long authorId) {
        Author author = getAuthor(authorId).get();
        Book book = author.getBooks()
                .stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new LibraryException(BOOK_NOT_FOUND.getMessage()));
        bookService.deleteBook(id);
    }

    private static AuthorResponse getAuthorResponse(Author foundAuthor, Optional<Author> author) {
        return new AuthorResponse(
                foundAuthor.getName(),
                foundAuthor.getEmail(),
                foundAuthor.getId(),
                author.get()
                        .getBooks()
                        .stream()
                        .map(book -> new BookResponse(book.getTitle(), book.getId(), book.getIsbn(), book.getPublicationYear())
                        ).collect(Collectors.toList()));
    }

    private Optional<Author> validateBookCreation(CreateBookRequest request) {
        validate(request.ISBN(), "ISBN");
        validate(request.title(), "Title");
        validate(request.publicationYear(), "Publication year");
        Optional<Author> author = authorRepository.findById(request.authorId());
        if(author.isEmpty()) throw new LibraryException(INVALID_CREDENTIALS.getMessage());
        return author;
    }


}
