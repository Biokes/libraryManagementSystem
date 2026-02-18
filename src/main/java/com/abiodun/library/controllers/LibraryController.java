package com.abiodun.library.controllers;

import com.abiodun.library.requests.CreateAuthorRequest;
import com.abiodun.library.requests.CreateBookRequest;
import com.abiodun.library.requests.UpdateBookRequest;
import com.abiodun.library.responses.*;
import com.abiodun.library.srvices.abstracts.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/")
public class LibraryController {
    @Autowired
    private LibraryService libraryService;

    @PostMapping("/author/create")
    public ResponseEntity<?> registerAuthor(@RequestBody CreateAuthorRequest request){
        CreateAuthorResponse dto = libraryService.register(request);
        return new ResponseEntity<>(new ApiResponse<>(true,dto),CREATED);
    }
    @PostMapping("/books")
    public ResponseEntity<?> createBook(@RequestBody CreateBookRequest request){
       CreateBookResponse response = libraryService.createBook(request);
       return new ResponseEntity<>(new ApiResponse<>(true,response),OK);
    }
    @GetMapping("/books")
    public ResponseEntity<?> getAllAuthorBooks(@RequestParam Long userId){
        AuthorResponse response = libraryService.fetchAllUserBooks(userId);
        return new ResponseEntity<>(new ApiResponse<>(true, response), OK);
    }
    @GetMapping("/books/{id}")
    public ResponseEntity<?> getBook(@PathVariable Long id) {
        BookResponse bookResponse = libraryService.getBook(id);
        return new ResponseEntity<>(new ApiResponse<>(true, bookResponse), OK);
    }
    @PutMapping("/books/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @RequestBody UpdateBookRequest request){
        BookResponse response = libraryService.updateBook(id,request);
        return new ResponseEntity<>(new ApiResponse<>(true, response), OK);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id, @RequestParam Long userId){
        libraryService.deleteBook(id, userId);
        return new ResponseEntity<>(new ApiResponse<>(true, "Book Deleted"), OK);
    }

}
