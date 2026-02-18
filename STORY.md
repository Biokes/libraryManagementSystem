# Development Story: Library Management System

## The Challenge

When I started building this Library Management System API, the requirements document provided a clear technical specification: create a RESTful API with Spring Boot to manage books and authors with proper relationships and security. However, there was one critical piece of information that wasn't explicitly stated in the requirements - **how to handle user/author identification in API operations**.

## The Dilemma: Missing User Context

The requirements specified:
- Create endpoints for CRUD operations on books
- Implement a One-to-Many relationship between Authors and Books
- Secure POST, PUT, and DELETE operations with authentication
- Use a "librarian" user for authentication

But here's what wasn't clear:

**When a librarian creates, updates, or deletes a book, how do we know which author the book belongs to?**

The requirements mentioned:
- "POST /api/books: Create a new book (must link to an existing Author ID)"
- "DELETE /api/books/{id}: Delete a book"

But they didn't specify:
- Should the authenticated librarian be able to manage ALL books?
- Should operations be restricted to specific authors?
- How do we maintain the author-book relationship during updates and deletes?

## My Solution: Passing Author ID as a Parameter

After analyzing the requirements and considering different approaches, I made a design decision that felt like the most pragmatic solution given the constraints:

### For Book Creation
I included `authorId` in the request body:
```json
{
  "title": "Book Title",
  "authorId": 1,
  "ISBN": "978-1234567890",
  "publicationYear": "2024"
}
```

This made sense because the requirement explicitly stated books "must link to an existing Author ID."

### For Book Updates and Deletes
Here's where I had to make an interpretive decision. I added `userId` (which represents the author ID) as a request parameter:

**Update Endpoint:**
```
PUT /api/api/books/{id}
Body: { "title": "...", "userId": 1, ... }
```

**Delete Endpoint:**
```
DELETE /api/api/books/{id}?userId=1
```

### Why I Made This Choice

1. **Relationship Integrity**: By requiring the author ID, I could verify that the book actually belongs to that author before allowing modifications or deletions. This prevents accidental or malicious operations on the wrong books.

2. **Explicit Context**: Rather than trying to infer context from the authenticated user (who is a "librarian", not an author), I made the author context explicit in each request.

3. **Validation Layer**: This approach allowed me to add a validation step:
   ```java
   // In deleteBook method
   Author author = getAuthor(authorId).get();
   Book book = author.getBooks()
           .stream()
           .filter(b -> b.getId().equals(id))
           .findFirst()
           .orElseThrow(() -> new LibraryException(BOOK_NOT_FOUND.getMessage()));
   ```

4. **Cascading Delete Support**: The design naturally supports the cascading delete requirement - when an author is deleted, all their books are automatically removed due to the JPA cascade configuration.

## The Trade-offs

### Advantages
- Clear ownership model
- Explicit relationship management
- Prevents unauthorized book modifications
- Supports the cascading delete feature naturally

### Disadvantages
- More verbose API calls (clients must provide author ID)
- Slightly confusing naming (`userId` when it's actually `authorId`)
- Not the most RESTful approach (a librarian should arguably manage all resources)
- Additional validation overhead

## Alternative Approaches I Considered

### Option 1: Librarian Manages Everything
The librarian could have full access to all books without author context:
```
DELETE /api/books/{id}  // Just delete any book
```

**Why I didn't choose this**: While simpler, it loses the relationship integrity checks and doesn't align well with the cascading delete requirement.

### Option 2: Author-Based Authentication
Make authors the authenticated users instead of a generic librarian:
```
Authentication: author1:password
DELETE /api/books/{id}  // Delete only my books
```

**Why I didn't choose this**: The requirements specifically mentioned a "librarian" user, not author-based authentication.

### Option 3: Separate Author Management Endpoints
Create nested routes under authors:
```
DELETE /api/authors/{authorId}/books/{bookId}
```

**Why I didn't choose this**: The requirements specified flat routes like `/api/books/{id}`, not nested routes.

## Challenges Encountered

### 1. Email Validation Bug
I initially had a regex pattern with a newline character:
```java
Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$\n")
```
This caused all email validations to fail. Fixed by removing the `\n`.

### 2. Password Encoding
Initially created the in-memory user with a plain text password, but BCryptPasswordEncoder was configured. This caused authentication to always fail. Fixed by encoding the password:
```java
User.builder()
    .password(passwordEncoder().encode("password"))
    .username("librarian")
    .build();
```

### 3. Missing Author Data
The `register()` method was creating an Author entity but not setting the name and email from the request. Fixed by explicitly setting these fields before saving.

### 4. Book-Author Relationship Not Set
When creating a book, I was adding it to the author's book list but not setting the author reference on the book itself. This broke the bidirectional relationship. Fixed by:
```java
book.setAuthor(author.get());
author.get().getBooks().add(book);
```

### 5. Update Not Persisting
The `updateBook()` method was modifying the book entity but not saving it back to the database. Added `bookRepository.save(book)` to persist changes.

## Lessons Learned

1. **Ambiguity in Requirements**: When requirements are ambiguous, document your assumptions and design decisions clearly. This STORY.md file is an example of that documentation.

2. **Relationship Management**: Bidirectional JPA relationships require careful management - both sides of the relationship must be updated.

3. **Security vs. Usability**: There's always a balance between strict security/validation and API usability. My choice favored security and relationship integrity.

4. **Testing is Critical**: Many of my bugs (email regex, password encoding, missing saves) would have been caught immediately with proper unit tests.

5. **RESTful Design**: Sometimes practical requirements conflict with pure RESTful principles. It's okay to make pragmatic choices, but document why.

## Conclusion

The decision to pass author IDs as parameters in update and delete operations was born out of necessity - the requirements didn't specify how to handle this context, and I needed a way to maintain relationship integrity. While not perfect, this approach provides a working solution that satisfies all the stated requirements while adding an extra layer of validation.
