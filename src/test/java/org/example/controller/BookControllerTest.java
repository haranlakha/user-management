package org.example.controller;

import org.example.BookTestSupport;
import org.example.entity.Book;
import org.example.security.SecurityConfiguration;
import org.example.utility.BookUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(SecurityConfiguration.class)
class BookControllerTest {

    private static final String BOOK_JSON = """
            {"title": "New Title", "author": "Second Author", "publisher": "New Press",
             "isbn": "9781861972712", "pages": 300, "price": 19.99, "year": 2025}
            """;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void clearBooks() {
        BookTestSupport.clearBooks();
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("ADMIN");
    }

    private static RequestPostProcessor regularUser() {
        return user("user").roles("USER");
    }

    // Admins

    @Test
    void adminCanCreateBook() throws Exception {
        mockMvc.perform(post("/api/books").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.isbn").value("9781861972712"));

        assertEquals(1, BookUtility.getAllBooks().size());
    }

    @Test
    void adminCanUpdateBook() throws Exception {
        Book book = BookTestSupport.savedBook();

        mockMvc.perform(put("/api/books/" + book.getId()).with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Second Author"));

        assertEquals("Second Author", BookUtility.getAllBooks().get(0).getAuthor());
    }

    @Test
    void adminCanDeleteBook() throws Exception {
        Book book = BookTestSupport.savedBook();

        mockMvc.perform(delete("/api/books/" + book.getId()).with(admin()).with(csrf()))
                .andExpect(status().isOk());

        assertTrue(BookUtility.getAllBooks().isEmpty());
    }

    @Test
    void updatingMissingBookReturns404() throws Exception {
        mockMvc.perform(put("/api/books/999999").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingMissingBookReturns404() throws Exception {
        mockMvc.perform(delete("/api/books/999999").with(admin()).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void changesWithoutCsrfTokenAreRejected() throws Exception {
        mockMvc.perform(post("/api/books").with(admin())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());

        assertTrue(BookUtility.getAllBooks().isEmpty());
    }

    // Regular users

    @Test
    void regularUserCanViewBooks() throws Exception {
        BookTestSupport.savedBook();

        mockMvc.perform(get("/api/books").with(regularUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Book"));
    }

    @Test
    void regularUserCannotCreateBook() throws Exception {
        mockMvc.perform(post("/api/books").with(regularUser()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());

        assertTrue(BookUtility.getAllBooks().isEmpty());
    }

    @Test
    void regularUserCannotUpdateBook() throws Exception {
        Book book = BookTestSupport.savedBook();

        mockMvc.perform(put("/api/books/" + book.getId()).with(regularUser()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());

        assertEquals("First Author", BookUtility.getAllBooks().get(0).getAuthor());
    }

    @Test
    void regularUserCannotDeleteBook() throws Exception {
        Book book = BookTestSupport.savedBook();

        mockMvc.perform(delete("/api/books/" + book.getId()).with(regularUser()).with(csrf()))
                .andExpect(status().isForbidden());

        assertEquals(1, BookUtility.getAllBooks().size());
    }

    // Not logged in

    @Test
    void viewingBooksRequiresLogin() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingBookRequiresLogin() throws Exception {
        mockMvc.perform(post("/api/books").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isUnauthorized());

        assertTrue(BookUtility.getAllBooks().isEmpty());
    }
}
