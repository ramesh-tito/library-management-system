package com.ramesh.library.model;

import java.time.LocalDate;

/** Records a book being issued to a member. */
public class Loan {
    private final int id;
    private final int bookId;
    private final int memberId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate; // null while the book is still out

    public Loan(int id, int bookId, int memberId, LocalDate issueDate, LocalDate dueDate, LocalDate returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public boolean isActive() { return returnDate == null; }

    public String toRecord() {
        return id + "|" + bookId + "|" + memberId + "|" + issueDate + "|" + dueDate + "|"
                + (returnDate == null ? "" : returnDate.toString());
    }

    public static Loan fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        LocalDate returned = p[5].isEmpty() ? null : LocalDate.parse(p[5]);
        return new Loan(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                LocalDate.parse(p[3]), LocalDate.parse(p[4]), returned);
    }
}
