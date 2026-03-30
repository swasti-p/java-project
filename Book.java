package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a borrowed book with borrower details and due date.
 */
public class Book {
    private String bookId;
    private String title;
    private String author;
    private String borrowerName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private boolean returned;

    public Book(String bookId, String title, String author,
                String borrowerName, LocalDate borrowDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.borrowerName = borrowerName;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returned = false;
    }

    // --- Computed helpers ---

    public long daysUntilDue() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    public boolean isOverdue() {
        return !returned && LocalDate.now().isAfter(dueDate);
    }

    public boolean isDueSoon(int withinDays) {
        long days = daysUntilDue();
        return !returned && days >= 0 && days <= withinDays;
    }

    public String getStatus() {
        if (returned) return "Returned";
        if (isOverdue()) return "OVERDUE by " + Math.abs(daysUntilDue()) + " day(s)";
        if (isDueSoon(3)) return "Due soon (" + daysUntilDue() + " day(s) left)";
        return "Active (" + daysUntilDue() + " day(s) left)";
    }

    // --- Getters and Setters ---

    public String getBookId()          { return bookId; }
    public String getTitle()           { return title; }
    public String getAuthor()          { return author; }
    public String getBorrowerName()    { return borrowerName; }
    public LocalDate getBorrowDate()   { return borrowDate; }
    public LocalDate getDueDate()      { return dueDate; }
    public boolean isReturned()        { return returned; }
    public void setReturned(boolean r) { this.returned = r; }

    /**
     * Serialise to a CSV line for file storage.
     * Format: bookId,title,author,borrowerName,borrowDate,dueDate,returned
     */
    public String toCsv() {
        return String.join(",",
                bookId,
                escapeCsv(title),
                escapeCsv(author),
                escapeCsv(borrowerName),
                borrowDate.toString(),
                dueDate.toString(),
                String.valueOf(returned));
    }

    /** Parse a CSV line back into a Book object. */
    public static Book fromCsv(String line) {
        String[] parts = line.split(",", 7);
        return new Book(
                parts[0],
                parts[1],
                parts[2],
                parts[3],
                LocalDate.parse(parts[4]),
                LocalDate.parse(parts[5])
        ) {{ setReturned(Boolean.parseBoolean(parts[6])); }};
    }

    private String escapeCsv(String value) {
        if (value.contains(",")) return "\"" + value + "\"";
        return value;
    }

    @Override
    public String toString() {
        return String.format("[%s] \"%s\" by %s | Borrower: %s | Due: %s | Status: %s",
                bookId, title, author, borrowerName, dueDate, getStatus());
    }
}
