package service;

import java.util.ArrayList;
import java.util.List;

import model.Book;

public class BookService {
    private ArrayList<Book> books = new ArrayList<>();

    public BookService() {
        loadSampleBooks();
    }

    private void loadSampleBooks() {
        books.add(new Book(
                "B001", "The Alchemist", "Paulo Coelho",
                "9780061122415", "Fiction", "Available"
        ));

        books.add(new Book(
                "B002", "Clean Code", "Robert C. Martin",
                "9780132350884", "Technology", "Available"
        ));

        books.add(new Book(
                "B003", "Pather Panchali", "Bibhutibhushan Bandyopadhyay",
                "9788171670331", "Classic", "Borrowed"
        ));
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public List<Book> searchBooks(String keyword) {
        ArrayList<Book> results = new ArrayList<>();
        String searchText = keyword.trim().toLowerCase();

        for (Book book : books) {
            if (book.getBookId().toLowerCase().contains(searchText)
                    || book.getTitle().toLowerCase().contains(searchText)
                    || book.getAuthor().toLowerCase().contains(searchText)
                    || book.getIsbn().toLowerCase().contains(searchText)
                    || book.getCategory().toLowerCase().contains(searchText)) {
                results.add(book);
            }
        }

        return results;
    }

    public boolean addBook(Book book) {
        if (findBook(book.getBookId()) != null) {
            return false;
        }

        books.add(book);
        return true;
    }

    public boolean updateBook(Book updatedBook) {
        Book existingBook = findBook(updatedBook.getBookId());

        if (existingBook == null) {
            return false;
        }

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setIsbn(updatedBook.getIsbn());
        existingBook.setCategory(updatedBook.getCategory());
        existingBook.setStatus(updatedBook.getStatus());

        return true;
    }

    public boolean deleteBook(String bookId) {
        Book book = findBook(bookId);

        if (book == null) {
            return false;
        }

        books.remove(book);
        return true;
    }

    private Book findBook(String bookId) {
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(bookId.trim())) {
                return book;
            }
        }

        return null;
    }
}