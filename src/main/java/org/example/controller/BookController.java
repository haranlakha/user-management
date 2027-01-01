package org.example.controller;

import org.example.entity.Book;
import org.example.utility.BookUtility;
import org.springframework.web.bind.annotation.*;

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
        return BookUtility.updateBook(id, book);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable int id) {
        BookUtility.deleteBook(id);
    }
}
