package com.library.ui;

import com.library.model.Book;
import com.library.service.BookService;
import com.library.storage.FileStorage;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console-based user interface.
 * Uses Scanner for input and formatted output for readability.
 */
public class ConsoleUI {

    private static final String SEPARATOR = "─".repeat(60);
    private final BookService service;
    private final Scanner scanner;

    public ConsoleUI() {
        FileStorage storage = new FileStorage("library_data.csv");
        this.service = new BookService(storage);
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner();
        // Show alert on startup if there are overdue / due-soon books
        showStartupAlerts();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            System.out.println();
            switch (choice) {
                case "1": addBorrowRecord();    break;
                case "2": markBookReturned();   break;
                case "3": viewActiveBooks();    break;
                case "4": viewOverdueBooks();   break;
                case "5": viewDueSoonBooks();   break;
                case "6": searchBooks();        break;
                case "7": viewSummary();        break;
                case "8": viewAllRecords();     break;
                case "0": running = false;      break;
                default:
                    System.out.println("  Invalid option. Please try again.");
            }
        }
        System.out.println("\n  Goodbye! Happy reading.");
        scanner.close();
    }

    // ─── Menu ────────────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║        LIBRARY BOOK RETURN REMINDER SYSTEM          ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printMenu() {
        System.out.println("\n  " + SEPARATOR);
        System.out.println("  MAIN MENU");
        System.out.println("  " + SEPARATOR);
        System.out.println("  1. Add borrow record");
        System.out.println("  2. Mark book as returned");
        System.out.println("  3. View all active borrows");
        System.out.println("  4. View overdue books");
        System.out.println("  5. View books due within 3 days");
        System.out.println("  6. Search (by title or borrower)");
        System.out.println("  7. Summary dashboard");
        System.out.println("  8. View full history");
        System.out.println("  0. Exit");
        System.out.println("  " + SEPARATOR);
        System.out.print("  Choice: ");
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    private void addBorrowRecord() {
        System.out.println("  ADD BORROW RECORD");
        System.out.println("  " + SEPARATOR);

        String title = prompt("  Book title       : ");
        String author = prompt("  Author           : ");
        String borrower = prompt("  Borrower name    : ");
        LocalDate dueDate = promptDate("  Due date (YYYY-MM-DD): ");

        Book added = service.addBook(title, author, borrower, dueDate);
        System.out.println("\n  ✓ Record added successfully:");
        System.out.println("    " + added);
    }

    private void markBookReturned() {
        System.out.println("  MARK AS RETURNED");
        System.out.println("  " + SEPARATOR);

        // Show active borrows for reference
        List<Book> active = service.getActiveBorrows();
        if (active.isEmpty()) {
            System.out.println("  No active borrows found.");
            return;
        }
        active.forEach(b -> System.out.println("  " + b));

        String id = prompt("\n  Enter Book ID to mark returned: ").toUpperCase();
        if (service.markReturned(id)) {
            System.out.println("  ✓ Book " + id + " marked as returned.");
        } else {
            System.out.println("  ✗ Book ID not found or already returned.");
        }
    }

    private void viewActiveBooks() {
        System.out.println("  ACTIVE BORROWS");
        System.out.println("  " + SEPARATOR);
        printBookList(service.getActiveBorrows(), "No active borrows.");
    }

    private void viewOverdueBooks() {
        System.out.println("  OVERDUE BOOKS  ⚠");
        System.out.println("  " + SEPARATOR);
        List<Book> overdue = service.getOverdueBooks();
        if (overdue.isEmpty()) {
            System.out.println("  No overdue books. Great!");
        } else {
            System.out.println("  ACTION REQUIRED: Please contact the borrowers below.\n");
            printBookList(overdue, "");
        }
    }

    private void viewDueSoonBooks() {
        System.out.println("  DUE WITHIN 3 DAYS");
        System.out.println("  " + SEPARATOR);
        printBookList(service.getDueSoonBooks(3), "No books due within 3 days.");
    }

    private void searchBooks() {
        System.out.println("  SEARCH");
        System.out.println("  " + SEPARATOR);
        System.out.println("  1. Search by borrower name");
        System.out.println("  2. Search by book title");
        System.out.print("  Choice: ");
        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            String name = prompt("  Borrower name: ");
            printBookList(service.searchByBorrower(name), "No results found.");
        } else if (choice.equals("2")) {
            String title = prompt("  Book title: ");
            printBookList(service.searchByTitle(title), "No results found.");
        } else {
            System.out.println("  Invalid option.");
        }
    }

    private void viewSummary() {
        System.out.println("  SUMMARY DASHBOARD");
        System.out.println("  " + SEPARATOR);
        Map<String, Integer> stats = service.getSummary();
        stats.forEach((k, v) -> System.out.printf("  %-25s : %d%n", k, v));
        System.out.println("\n  Data file: " + new FileStorage("library_data.csv").getFilePath().toAbsolutePath());
    }

    private void viewAllRecords() {
        System.out.println("  FULL HISTORY");
        System.out.println("  " + SEPARATOR);
        printBookList(service.getAllBooks(), "No records found.");
    }

    // ─── Startup alerts ──────────────────────────────────────────────────────

    private void showStartupAlerts() {
        List<Book> overdue = service.getOverdueBooks();
        List<Book> soon = service.getDueSoonBooks(3);

        if (!overdue.isEmpty() || !soon.isEmpty()) {
            System.out.println("  ⚠  ATTENTION");
            System.out.println("  " + SEPARATOR);
            if (!overdue.isEmpty())
                System.out.println("  " + overdue.size() + " book(s) are OVERDUE.");
            if (!soon.isEmpty())
                System.out.println("  " + soon.size() + " book(s) are due within 3 days.");
            System.out.println("  " + SEPARATOR);
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void printBookList(List<Book> list, String emptyMessage) {
        if (list.isEmpty()) {
            System.out.println("  " + emptyMessage);
        } else {
            list.forEach(b -> System.out.println("  " + b));
            System.out.println("\n  Total: " + list.size() + " record(s).");
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private LocalDate promptDate(String message) {
        while (true) {
            String input = prompt(message);
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date format. Please use YYYY-MM-DD.");
            }
        }
    }
}
