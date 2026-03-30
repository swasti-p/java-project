package com.library.service;

import com.library.model.Book;
import com.library.storage.FileStorage;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {

    private static Path tempFile;
    private BookService service;

    @BeforeAll
    static void createTempFile() throws IOException {
        tempFile = Files.createTempFile("lib_test_", ".csv");
    }

    @AfterAll
    static void deleteTempFile() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @BeforeEach
    void setup() throws IOException {
        // Clear the file before each test
        Files.writeString(tempFile, "");
        service = new BookService(new FileStorage(tempFile.toString()));
    }

    @Test
    void testAddBook() {
        Book b = service.addBook("The Pragmatic Programmer", "Hunt & Thomas",
                "Bob", LocalDate.now().plusDays(14));
        assertNotNull(b);
        assertEquals("BK001", b.getBookId());
        assertEquals(1, service.getActiveBorrows().size());
    }

    @Test
    void testMarkReturned() {
        service.addBook("Refactoring", "Fowler", "Carol", LocalDate.now().plusDays(7));
        boolean result = service.markReturned("BK001");
        assertTrue(result);
        assertEquals(0, service.getActiveBorrows().size());
    }

    @Test
    void testGetOverdueBooks() {
        service.addBook("Book A", "Author", "Dave", LocalDate.now().minusDays(3));
        service.addBook("Book B", "Author", "Eve",  LocalDate.now().plusDays(5));
        assertEquals(1, service.getOverdueBooks().size());
    }

    @Test
    void testSearchByBorrower() {
        service.addBook("Book A", "Author", "John Smith", LocalDate.now().plusDays(5));
        service.addBook("Book B", "Author", "Jane Doe",   LocalDate.now().plusDays(5));

        List<Book> results = service.searchByBorrower("john");
        assertEquals(1, results.size());
        assertEquals("John Smith", results.get(0).getBorrowerName());
    }

    @Test
    void testGetDueSoonBooks() {
        service.addBook("Book X", "Author", "Frank", LocalDate.now().plusDays(2));
        service.addBook("Book Y", "Author", "Grace", LocalDate.now().plusDays(10));
        assertEquals(1, service.getDueSoonBooks(3).size());
    }

    @Test
    void testSummaryKeys() {
        service.addBook("T", "A", "H", LocalDate.now().plusDays(5));
        var summary = service.getSummary();
        assertTrue(summary.containsKey("Total Records"));
        assertTrue(summary.containsKey("Active Borrows"));
        assertTrue(summary.containsKey("Overdue"));
    }
}
