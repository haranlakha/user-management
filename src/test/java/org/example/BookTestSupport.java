package org.example;

import org.example.entity.Book;
import org.example.utility.BookUtility;
import org.hibernate.Session;
import org.hibernate.Transaction;

public final class BookTestSupport {

    private BookTestSupport() {
    }

    public static void clearBooks() {
        // Never delete anything unless this is the in-memory test database
        Object url = BookUtility.getSessionFactory().getProperties().get("hibernate.connection.url");
        if (url == null || !url.toString().startsWith("jdbc:h2:mem:")) {
            throw new IllegalStateException("Tests must use the in-memory H2 database");
        }
        runSql("DELETE FROM book");
    }

    public static void runSql(String sql) {
        try (Session session = BookUtility.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.createNativeMutationQuery(sql).executeUpdate();
            transaction.commit();
        }
    }

    public static Book newBook() {
        Book book = new Book();
        book.setTitle("Test Book");
        book.setAuthor("First Author");
        book.setPublisher("Test Press");
        book.setIsbn("9780306406157");
        book.setPages(200);
        book.setPrice(9.99);
        book.setYear(2024);
        return book;
    }

    public static Book savedBook() {
        Book book = newBook();
        BookUtility.createBook(book);
        return book;
    }
}
