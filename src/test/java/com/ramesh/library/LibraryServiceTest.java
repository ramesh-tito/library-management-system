package com.ramesh.library;

import com.ramesh.library.model.Book;
import com.ramesh.library.model.Member;
import com.ramesh.library.repository.LibraryRepository;
import com.ramesh.library.service.LibraryException;
import com.ramesh.library.service.LibraryService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/** Dependency-free tests: run with  java -cp out com.ramesh.library.LibraryServiceTest */
public class LibraryServiceTest {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        issueAndReturnOnTime();
        lateReturnChargesFine();
        cannotIssueIssuedBook();
        memberLimitIsEnforced();
        dataSurvivesRestart();
        System.out.println(passed + " tests passed");
    }

    private static Clock clockAt(String isoInstant) {
        return Clock.fixed(Instant.parse(isoInstant), ZoneOffset.UTC);
    }

    private static LibraryService newService(Path dir, Clock clock) {
        return new LibraryService(new LibraryRepository(dir), clock);
    }

    private static void issueAndReturnOnTime() throws Exception {
        LibraryService s = newService(Files.createTempDirectory("lib"), clockAt("2026-01-01T10:00:00Z"));
        Book b = s.addBook("Ponniyin Selvan", "Kalki");
        Member m = s.registerMember("Ramesh");
        s.issueBook(b.getId(), m.getId());
        check(!b.isAvailable(), "book should be unavailable after issue");
        check(s.returnBook(b.getId()) == 0, "no fine when returned on time");
        check(b.isAvailable(), "book should be available after return");
    }

    private static void lateReturnChargesFine() throws Exception {
        Path dir = Files.createTempDirectory("lib");
        LibraryService early = newService(dir, clockAt("2026-01-01T10:00:00Z"));
        Book b = early.addBook("Silappathikaram", "Ilango Adigal");
        Member m = early.registerMember("Ramesh");
        early.issueBook(b.getId(), m.getId());
        // 20 days later => 6 days late (14 day loan) => 6 * Rs.2
        LibraryService late = newService(dir, clockAt("2026-01-21T10:00:00Z"));
        check(late.overdueLoans().size() == 1, "loan should be overdue");
        check(late.returnBook(b.getId()) == 12, "fine should be Rs. 12");
    }

    private static void cannotIssueIssuedBook() throws Exception {
        LibraryService s = newService(Files.createTempDirectory("lib"), clockAt("2026-01-01T10:00:00Z"));
        Book b = s.addBook("Kumari Kandam", "Ramesh");
        Member m1 = s.registerMember("A");
        Member m2 = s.registerMember("B");
        s.issueBook(b.getId(), m1.getId());
        expectError(() -> s.issueBook(b.getId(), m2.getId()), "double issue must fail");
    }

    private static void memberLimitIsEnforced() throws Exception {
        LibraryService s = newService(Files.createTempDirectory("lib"), clockAt("2026-01-01T10:00:00Z"));
        Member m = s.registerMember("A");
        for (int i = 1; i <= LibraryService.MAX_ACTIVE_LOANS; i++) {
            s.issueBook(s.addBook("Book " + i, "X").getId(), m.getId());
        }
        Book extra = s.addBook("One too many", "X");
        expectError(() -> s.issueBook(extra.getId(), m.getId()), "limit must be enforced");
    }

    private static void dataSurvivesRestart() throws Exception {
        Path dir = Files.createTempDirectory("lib");
        LibraryService first = newService(dir, clockAt("2026-01-01T10:00:00Z"));
        first.addBook("Thirukkural", "Thiruvalluvar");
        LibraryService second = newService(dir, clockAt("2026-01-01T10:00:00Z"));
        check(second.searchBooks("valluvar").size() == 1, "book should be reloaded from disk");
    }

    private static void expectError(Runnable r, String message) {
        try {
            r.run();
        } catch (LibraryException e) {
            passed++;
            return;
        }
        throw new AssertionError(message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }
}
