package com.ramesh.library.ui;

import com.ramesh.library.model.Book;
import com.ramesh.library.model.Loan;
import com.ramesh.library.model.Member;
import com.ramesh.library.repository.LibraryRepository;
import com.ramesh.library.service.LibraryException;
import com.ramesh.library.service.LibraryService;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Scanner;

/** Console menu for the Library Management System. */
public class Main {
    public static void main(String[] args) {
        LibraryRepository repo = new LibraryRepository(Path.of("data"));
        LibraryService service = new LibraryService(repo, Clock.systemDefaultZone());
        Scanner in = new Scanner(System.in);

        System.out.println("=== Library Management System ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        Book b = service.addBook(ask(in, "Title: "), ask(in, "Author: "));
                        System.out.println("Added: " + b);
                    }
                    case "2" -> {
                        Member m = service.registerMember(ask(in, "Member name: "));
                        System.out.println("Registered: " + m);
                    }
                    case "3" -> printAll(service.allBooks(), "No books yet.");
                    case "4" -> printAll(service.searchBooks(ask(in, "Search (title/author): ")), "No match found.");
                    case "5" -> {
                        Loan loan = service.issueBook(askInt(in, "Book id: "), askInt(in, "Member id: "));
                        System.out.println("Issued. Due date: " + loan.getDueDate());
                    }
                    case "6" -> {
                        int fine = service.returnBook(askInt(in, "Book id: "));
                        System.out.println(fine == 0 ? "Returned on time." : "Returned late. Fine: Rs. " + fine);
                    }
                    case "7" -> printOverdue(service);
                    case "8" -> printAll(service.allMembers(), "No members yet.");
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye!");
    }

    private static void printMenu() {
        System.out.println("""

                1. Add book        5. Issue book
                2. Add member      6. Return book
                3. List books      7. Overdue books
                4. Search books    8. List members
                0. Exit""");
        System.out.print("Choose: ");
    }

    private static void printOverdue(LibraryService service) {
        List<Loan> overdue = service.overdueLoans();
        if (overdue.isEmpty()) {
            System.out.println("No overdue books.");
            return;
        }
        for (Loan l : overdue) {
            System.out.printf("%s - %s (due %s, fine so far Rs. %d)%n",
                    service.bookTitle(l.getBookId()), service.memberName(l.getMemberId()),
                    l.getDueDate(), service.currentFine(l));
        }
    }

    private static <T> void printAll(List<T> items, String emptyMessage) {
        if (items.isEmpty()) System.out.println(emptyMessage);
        else items.forEach(System.out::println);
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }

    private static int askInt(Scanner in, String prompt) {
        try {
            return Integer.parseInt(ask(in, prompt).trim());
        } catch (NumberFormatException e) {
            throw new LibraryException("Please enter a number.");
        }
    }
}
