package org.example.utility;

import org.example.entity.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class BookUtility {

    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration().configure().buildSessionFactory();
        } catch (Throwable sessionFactoryException) {
            System.err.println("buildSessionFactory failed: " + sessionFactoryException.getMessage());
            throw new ExceptionInInitializerError(sessionFactoryException);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static List<Book> getAllBooks() {
        Session session = getSessionFactory().openSession();
        try {
            return session.createQuery("from Book", Book.class).list();
        } catch (Exception getAllBooksException) {
            System.err.println("getAllBooks failed: " + getAllBooksException.getMessage());
            throw new RuntimeException("Failed to get books", getAllBooksException);
        } finally {
            session.close();
        }
    }

    public static void createBook(Book book) {
        Session session = getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            session.persist(book);
            transaction.commit();
        } catch (Exception createBookException) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("createBook failed: " + createBookException.getMessage());
            throw new RuntimeException("Failed to create book", createBookException);
        } finally {
            session.close();
        }
    }

    public static Book updateBook(int id, Book updatedBook) {
        Session session = getSessionFactory().openSession();
        Transaction transaction = null;

        try {

            Book updateBook = session.get(Book.class, id);

            if (updateBook == null) {
                return null;
            }

            transaction = session.beginTransaction();

            updateBook.setTitle(updatedBook.getTitle());
            updateBook.setPublisher(updatedBook.getPublisher());
            updateBook.setIsbn(updatedBook.getIsbn());
            updateBook.setPages(updatedBook.getPages());
            updateBook.setPrice(updatedBook.getPrice());
            updateBook.setYear(updatedBook.getYear());
            updateBook.setAuthor(updatedBook.getAuthor());

            transaction.commit();

            return updateBook;

        } catch (Exception updateBookException) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("updateBook failed: " + updateBookException.getMessage());
            throw new RuntimeException("Failed to update book", updateBookException);
        } finally {
            session.close();
        }
    }

    // Returns false if the book doesn't exist
    public static boolean deleteBook(int id) {
        Session session = getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();

            Book deletedBook = session.get(Book.class, id);

            if (deletedBook == null) {
                transaction.rollback();
                return false;
            }

            session.remove(deletedBook);
            transaction.commit();
            return true;
        } catch (Exception deleteBookException) {

            if (transaction != null) {
                transaction.rollback();
            }

            System.err.println("deleteBook failed: " + deleteBookException.getMessage());
            throw new RuntimeException("Failed to delete book", deleteBookException);
        } finally {
            session.close();
        }
    }
}
