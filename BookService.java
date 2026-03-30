package com.library.service;

import com.library.model.Book;
import com.library.storage.FileStorage;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer: handles all book-related operations.
 * Demonstrates use of ArrayList, streams, and lambda expressions.
 */
public class BookService {

    private final List<Book> books;
    private final FileStorage storage;
    private int idCounter;

    public BookService(FileStorage storage) {
        this.storage = storage;
        this.books = new ArrayList<>(storage.loadAll());
        // Derive next ID from existing records
        this.idCounter = books.stream()
                .map(Book::getBookId)
                .filter(id -> id.startsWith("BK"))
                .mapToInt(id -> {
                    try { return Integer.parseInt(id.substring(2)); }
                    catch (NumberFormatException e) { return 0; }
                })
                .max()
                .orElse(0) + 1;
    }

    /** Add a new borrow record. */
    public Book addBook(String title, String author, String borrowerName,
                        LocalDate dueDate) {
        String id = String.format("BK%03d", idCounter++);
        Book book = new Book(id, title, author, borrowerName, LocalDate.now(), dueDate);
        books.add(book);
        storage.saveAll(books);
        return book;
    }

    /** Mark a book as returned by its ID. */
    public boolean markReturned(String bookId) {
        for (Book b : books) {
            if (b.getBookId().equalsIgnoreCase(bookId) && !b.isReturned()) {
                b.setReturned(true);
                storage.saveAll(books);
                return true;
            }
        }
        return false;
    }

    /** All currently borrowed (not returned) books. */
    public List<Book> getActiveBorrows() {
        return books.stream()
                .filter(b -> !b.isReturned())
                .collect(Collectors.toList());
    }

    /** All overdue books. */
    public List<Book> getOverdueBooks() {
        return books.stream()
                .filter(Book::isOverdue)
                .collect(Collectors.toList());
    }

    /** Books due within the given number of days. */
    public List<Book> getDueSoonBooks(int withinDays) {
        return books.stream()
                .filter(b -> b.isDueSoon(withinDays))
                .collect(Collectors.toList());
    }

    /** All books (including returned). */
    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    /** Search by borrower name (case-insensitive partial match). */
    public List<Book> searchByBorrower(String name) {
        String lower = name.toLowerCase();
        return books.stream()
                .filter(b -> b.getBorrowerName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /** Search by book title (case-insensitive partial match). */
    public List<Book> searchByTitle(String title) {
        String lower = title.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /** Summary statistics map. */
    public Map<String, Integer> getSummary() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Total Records", books.size());
        map.put("Active Borrows", (int) books.stream().filter(b -> !b.isReturned()).count());
        map.put("Overdue", getOverdueBooks().size());
        map.put("Due Within 3 Days", getDueSoonBooks(3).size());
        map.put("Returned", (int) books.stream().filter(Book::isReturned).count());
        return map;
    }
}
