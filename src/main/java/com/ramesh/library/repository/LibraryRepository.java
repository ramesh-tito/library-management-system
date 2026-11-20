package com.ramesh.library.repository;

import com.ramesh.library.model.Book;
import com.ramesh.library.model.Loan;
import com.ramesh.library.model.Member;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Keeps books, members and loans in memory and persists them as
 * plain text files (one record per line) inside a data directory.
 */
public class LibraryRepository {
    private final Path dir;
    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    public LibraryRepository(Path dir) {
        this.dir = dir;
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        books.addAll(load("books.txt", Book::fromRecord));
        members.addAll(load("members.txt", Member::fromRecord));
        loans.addAll(load("loans.txt", Loan::fromRecord));
    }

    public List<Book> books() { return books; }
    public List<Member> members() { return members; }
    public List<Loan> loans() { return loans; }

    public int nextBookId() { return books.stream().mapToInt(Book::getId).max().orElse(0) + 1; }
    public int nextMemberId() { return members.stream().mapToInt(Member::getId).max().orElse(0) + 1; }
    public int nextLoanId() { return loans.stream().mapToInt(Loan::getId).max().orElse(0) + 1; }

    /** Writes everything to disk. Called after every change. */
    public void save() {
        write("books.txt", books.stream().map(Book::toRecord).toList());
        write("members.txt", members.stream().map(Member::toRecord).toList());
        write("loans.txt", loans.stream().map(Loan::toRecord).toList());
    }

    private <T> List<T> load(String file, Function<String, T> parser) {
        Path path = dir.resolve(file);
        if (!Files.exists(path)) return new ArrayList<>();
        try {
            return Files.readAllLines(path).stream()
                    .filter(line -> !line.isBlank())
                    .map(parser)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void write(String file, List<String> lines) {
        try {
            Files.write(dir.resolve(file), lines);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
