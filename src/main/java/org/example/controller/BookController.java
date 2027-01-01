package org.example.controller;

import org.example.entity.Book;
import org.example.utility.BookUtility;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @PostMapping
    public Book createBook(@RequestBody Book book) {
        BookUtility.createBook(book);
        return book;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return BookUtility.getAllBooks();
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable int id, @RequestBody Book book) {
        Book updatedBook = BookUtility.updateBook(id, book);
        if (updatedBook == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return updatedBook;
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable int id) {
        if (!BookUtility.deleteBook(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
    }
}
