package com.library.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    private Book makeBook(int dueDaysFromNow) {
        LocalDate due = LocalDate.now().plusDays(dueDaysFromNow);
        return new Book("BK001", "Clean Code", "Robert Martin",
                "Alice", LocalDate.now().minusDays(5), due);
    }

    @Test
    void testIsOverdue() {
        Book overdue = makeBook(-2);
        assertTrue(overdue.isOverdue());

        Book notOverdue = makeBook(3);
        assertFalse(notOverdue.isOverdue());
    }

    @Test
    void testIsDueSoon() {
        Book dueSoon = makeBook(2);
        assertTrue(dueSoon.isDueSoon(3));

        Book notSoon = makeBook(10);
        assertFalse(notSoon.isDueSoon(3));
    }

    @Test
    void testReturnedBookNotOverdue() {
        Book returned = makeBook(-5);
        returned.setReturned(true);
        assertFalse(returned.isOverdue());
    }

    @Test
    void testCsvRoundTrip() {
        Book original = makeBook(7);
        String csv = original.toCsv();
        Book parsed = Book.fromCsv(csv);

        assertEquals(original.getBookId(), parsed.getBookId());
        assertEquals(original.getTitle(), parsed.getTitle());
        assertEquals(original.getBorrowerName(), parsed.getBorrowerName());
        assertEquals(original.getDueDate(), parsed.getDueDate());
    }

    @Test
    void testStatusLabels() {
        Book overdue = makeBook(-1);
        assertTrue(overdue.getStatus().contains("OVERDUE"));

        Book active = makeBook(10);
        assertTrue(active.getStatus().contains("Active"));
    }
}
