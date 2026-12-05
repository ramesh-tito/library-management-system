package com.ramesh.library.service;

import com.ramesh.library.model.Book;
import com.ramesh.library.model.Loan;
import com.ramesh.library.model.Member;
import com.ramesh.library.repository.LibraryRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/** All the business rules of the library live here. */
public class LibraryService {
    public static final int LOAN_DAYS = 14;
    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int FINE_PER_DAY = 2; // Rs. per overdue day

    private final LibraryRepository repo;
    private final Clock clock;

    public LibraryService(LibraryRepository repo, Clock clock) {
        this.repo = repo;
        this.clock = clock;
    }

    public Book addBook(String title, String author) {
        title = clean(title);
        author = clean(author);
        if (title.isEmpty() || author.isEmpty()) {
            throw new LibraryException("Title and author are required.");
        }
        Book book = new Book(repo.nextBookId(), title, author, true);
        repo.books().add(book);
        repo.save();
        return book;
    }

    public Member registerMember(String name) {
        name = clean(name);
        if (name.isEmpty()) throw new LibraryException("Member name is required.");
        Member member = new Member(repo.nextMemberId(), name);
        repo.members().add(member);
        repo.save();
        return member;
    }

    public Loan issueBook(int bookId, int memberId) {
        Book book = findBook(bookId);
        findMember(memberId);
        if (!book.isAvailable()) {
            throw new LibraryException("Book is already issued.");
        }
        long active = repo.loans().stream()
                .filter(l -> l.getMemberId() == memberId && l.isActive())
                .count();
        if (active >= MAX_ACTIVE_LOANS) {
            throw new LibraryException("Member already has " + MAX_ACTIVE_LOANS + " books issued.");
        }
        LocalDate today = today();
        Loan loan = new Loan(repo.nextLoanId(), bookId, memberId, today, today.plusDays(LOAN_DAYS), null);
        repo.loans().add(loan);
        book.setAvailable(false);
        repo.save();
        return loan;
    }

    /** Returns the book and gives back the fine to be paid (0 if on time). */
    public int returnBook(int bookId) {
        Book book = findBook(bookId);
        Loan loan = repo.loans().stream()
                .filter(l -> l.getBookId() == bookId && l.isActive())
                .findFirst()
                .orElseThrow(() -> new LibraryException("This book is not currently issued."));
        LocalDate today = today();
        loan.setReturnDate(today);
        book.setAvailable(true);
        repo.save();
        return fineFor(loan.getDueDate(), today);
    }

    public List<Book> searchBooks(String keyword) {
        String k = keyword.trim().toLowerCase(Locale.ROOT);
        return repo.books().stream()
                .filter(b -> b.getTitle().toLowerCase(Locale.ROOT).contains(k)
                        || b.getAuthor().toLowerCase(Locale.ROOT).contains(k))
                .toList();
    }

    public List<Book> allBooks() { return List.copyOf(repo.books()); }
    public List<Member> allMembers() { return List.copyOf(repo.members()); }

    public List<Loan> overdueLoans() {
        LocalDate today = today();
        return repo.loans().stream()
                .filter(l -> l.isActive() && l.getDueDate().isBefore(today))
                .toList();
    }

    public int currentFine(Loan loan) {
        return fineFor(loan.getDueDate(), today());
    }

    public String bookTitle(int bookId) { return findBook(bookId).getTitle(); }
    public String memberName(int memberId) { return findMember(memberId).getName(); }

    static int fineFor(LocalDate due, LocalDate returned) {
        long lateDays = ChronoUnit.DAYS.between(due, returned);
        return lateDays > 0 ? (int) lateDays * FINE_PER_DAY : 0;
    }

    private Book findBook(int id) {
        return repo.books().stream().filter(b -> b.getId() == id).findFirst()
                .orElseThrow(() -> new LibraryException("No book with id " + id));
    }

    private Member findMember(int id) {
        return repo.members().stream().filter(m -> m.getId() == id).findFirst()
                .orElseThrow(() -> new LibraryException("No member with id " + id));
    }

    private LocalDate today() { return LocalDate.now(clock); }

    /** '|' is our file separator, so keep it out of user input. */
    private static String clean(String s) {
        return s == null ? "" : s.replace("|", " ").trim();
    }
}
