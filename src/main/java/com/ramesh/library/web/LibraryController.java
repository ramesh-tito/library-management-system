package com.ramesh.library.web;

import com.ramesh.library.model.Book;
import com.ramesh.library.model.Loan;
import com.ramesh.library.model.Member;
import com.ramesh.library.service.LibraryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** REST API used by the web page. Each method calls LibraryService and returns JSON. */
@RestController
@RequestMapping("/api")
public class LibraryController {

    public record BookRequest(String title, String author) { }
    public record MemberRequest(String name) { }
    public record IssueRequest(int bookId, int memberId) { }
    public record ReturnRequest(int bookId) { }
    public record ReturnResult(int fine) { }
    public record OverdueItem(int loanId, String bookTitle, String memberName, LocalDate dueDate, int fine) { }

    private final LibraryService service;
    // LibraryService is not thread-safe, and web requests can arrive at the same time.
    private final Object lock = new Object();

    public LibraryController(LibraryService service) {
        this.service = service;
    }

    @GetMapping("/books")
    public List<Book> books(@RequestParam(name = "search", required = false) String search) {
        synchronized (lock) {
            if (search == null || search.isBlank()) {
                return service.allBooks();
            }
            return service.searchBooks(search);
        }
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@RequestBody BookRequest request) {
        synchronized (lock) {
            return service.addBook(request.title(), request.author());
        }
    }

    @GetMapping("/members")
    public List<Member> members() {
        synchronized (lock) {
            return service.allMembers();
        }
    }

    @PostMapping("/members")
    @ResponseStatus(HttpStatus.CREATED)
    public Member addMember(@RequestBody MemberRequest request) {
        synchronized (lock) {
            return service.registerMember(request.name());
        }
    }

    @PostMapping("/loans")
    @ResponseStatus(HttpStatus.CREATED)
    public Loan issueBook(@RequestBody IssueRequest request) {
        synchronized (lock) {
            return service.issueBook(request.bookId(), request.memberId());
        }
    }

    @PostMapping("/returns")
    public ReturnResult returnBook(@RequestBody ReturnRequest request) {
        synchronized (lock) {
            return new ReturnResult(service.returnBook(request.bookId()));
        }
    }

    @GetMapping("/loans/overdue")
    public List<OverdueItem> overdue() {
        synchronized (lock) {
            return service.overdueLoans().stream()
                    .map(l -> new OverdueItem(
                            l.getId(),
                            service.bookTitle(l.getBookId()),
                            service.memberName(l.getMemberId()),
                            l.getDueDate(),
                            service.currentFine(l)))
                    .toList();
        }
    }
}
