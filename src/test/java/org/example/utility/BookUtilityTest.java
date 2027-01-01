package org.example.utility;

import org.example.BookTestSupport;
import org.example.entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookUtilityTest {

    @BeforeEach
    void clearBooks() {
        BookTestSupport.clearBooks();
    }

    @Test
    void createBookSavesEveryField() {
        Book created = BookTestSupport.savedBook();

        List<Book> books = BookUtility.getAllBooks();
        assertEquals(1, books.size());
        Book saved = books.get(0);
        assertTrue(saved.getId() > 0);
        assertEquals(created.getId(), saved.getId());
        assertEquals("Test Book", saved.getTitle());
        assertEquals("First Author", saved.getAuthor());
        assertEquals("Test Press", saved.getPublisher());
        assertEquals("9780306406157", saved.getIsbn());
        assertEquals(200, saved.getPages());
        assertEquals(9.99, saved.getPrice());
        assertEquals(2024, saved.getYear());
    }

    @Test
    void isbnKeepsLeadingZeros() {
        Book book = BookTestSupport.newBook();
        book.setIsbn("0306406152");
        BookUtility.createBook(book);

        assertEquals("0306406152", BookUtility.getAllBooks().get(0).getIsbn());
    }

    @Test
    void getAllBooksReturnsEmptyListWhenThereAreNoBooks() {
        assertTrue(BookUtility.getAllBooks().isEmpty());
    }

    @Test
    void updateBookChangesEveryField() {
        int id = BookTestSupport.savedBook().getId();

        Book changes = new Book();
        changes.setTitle("New Title");
        changes.setAuthor("Second Author");
        changes.setPublisher("New Press");
        changes.setIsbn("9781861972712");
        changes.setPages(300);
        changes.setPrice(19.99);
        changes.setYear(2025);
        assertNotNull(BookUtility.updateBook(id, changes));

        List<Book> books = BookUtility.getAllBooks();
        assertEquals(1, books.size());
        Book saved = books.get(0);
        assertEquals(id, saved.getId());
        assertEquals("New Title", saved.getTitle());
        assertEquals("Second Author", saved.getAuthor());
        assertEquals("New Press", saved.getPublisher());
        assertEquals("9781861972712", saved.getIsbn());
        assertEquals(300, saved.getPages());
        assertEquals(19.99, saved.getPrice());
        assertEquals(2025, saved.getYear());
    }

    @Test
    void updateBookReturnsNullWhenBookDoesNotExist() {
        assertNull(BookUtility.updateBook(999999, BookTestSupport.newBook()));
    }

    @Test
    void deleteBookRemovesOnlyThatBook() {
        Book deleted = BookTestSupport.savedBook();
        Book kept = BookTestSupport.savedBook();

        assertTrue(BookUtility.deleteBook(deleted.getId()));

        List<Book> books = BookUtility.getAllBooks();
        assertEquals(1, books.size());
        assertEquals(kept.getId(), books.get(0).getId());
    }

    @Test
    void deleteBookReturnsFalseWhenBookDoesNotExist() {
        assertFalse(BookUtility.deleteBook(999999));
    }

    @Test
    void databaseErrorsAreThrownInsteadOfHidden() {
        // Hide the table so that every query fails
        BookTestSupport.runSql("ALTER TABLE book RENAME TO book_hidden");
        try {
            assertThrows(RuntimeException.class, BookUtility::getAllBooks);
            assertThrows(RuntimeException.class, () -> BookUtility.createBook(BookTestSupport.newBook()));
            assertThrows(RuntimeException.class, () -> BookUtility.updateBook(1, BookTestSupport.newBook()));
            assertThrows(RuntimeException.class, () -> BookUtility.deleteBook(1));
        } finally {
            BookTestSupport.runSql("ALTER TABLE book_hidden RENAME TO book");
        }
    }
}
