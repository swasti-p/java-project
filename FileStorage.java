package com.library.storage;

import com.library.model.Book;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing book records to a CSV flat file.
 * Demonstrates Java File I/O with BufferedReader / BufferedWriter.
 */
public class FileStorage {

    private static final String HEADER = "bookId,title,author,borrowerName,borrowDate,dueDate,returned";
    private final Path filePath;

    public FileStorage(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    /** Load all book records from the CSV file. Returns empty list if file missing. */
    public List<Book> loadAll() {
        List<Book> books = new ArrayList<>();
        if (!Files.exists(filePath)) return books;

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // skip header
                line = line.trim();
                if (!line.isEmpty()) {
                    try {
                        books.add(Book.fromCsv(line));
                    } catch (Exception e) {
                        System.err.println("Warning: skipping malformed record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading data file: " + e.getMessage());
        }
        return books;
    }

    /** Persist all book records to the CSV file (overwrites). */
    public void saveAll(List<Book> books) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(HEADER);
            writer.newLine();
            for (Book b : books) {
                writer.write(b.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    public Path getFilePath() { return filePath; }
}
