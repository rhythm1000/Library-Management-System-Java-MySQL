package com.library;

import com.library.controller.AdminController;
import com.library.dao.BookDAO;
import com.library.dao.MemberDAO;
import com.library.dao.IssueDAO;
import com.library.models.Book;
import com.library.models.Member;
import com.library.util.ConsoleUtil;

import java.time.LocalDate;
import java.util.List;

public class App {
    public static void main(String[] args) throws Exception {
        AdminController admin = new AdminController();
        System.out.println("=== Library Management CLI ===");
        String user = ConsoleUtil.readLine("Username: ");
        String pass = ConsoleUtil.readLine("Password: ");
        if (!admin.login(user, pass)) {
            System.out.println("Invalid credentials. Exiting."); return;
        }
        BookDAO bookDAO = new BookDAO();
        MemberDAO memberDAO = new MemberDAO();
        IssueDAO issueDAO = new IssueDAO();

        boolean run = true;
        while (run) {
            System.out.println("\n1) Book Management\n2) Member Management\n3) Issue/Return\n4) Exit");
            int ch = ConsoleUtil.readInt("Choose: ");
            switch (ch) {
                case 1:
                    System.out.println("a) Add book\nb) Search by title");
                    String bch = ConsoleUtil.readLine("Choose: ");
                    if ("a".equalsIgnoreCase(bch)) {
                        String title = ConsoleUtil.readLine("Title: ");
                        String author = ConsoleUtil.readLine("Author: ");
                        String pub = ConsoleUtil.readLine("Publisher: ");
                        int year = ConsoleUtil.readInt("Year: ");
                        Book b = new Book(title, author, pub, year);
                        bookDAO.addBook(b);
                        System.out.println("Added."); 
                    } else if ("b".equalsIgnoreCase(bch)) {
                        String q = ConsoleUtil.readLine("Search title: ");
                        List<Book> res = bookDAO.searchByTitle(q);
                        res.forEach(System.out::println);
                    }
                    break;
                case 2:
                    System.out.println("a) Register member\nb) Search by name");
                    String mch = ConsoleUtil.readLine("Choose: ");
                    if ("a".equalsIgnoreCase(mch)) {
                        String name = ConsoleUtil.readLine("Name: ");
                        String email = ConsoleUtil.readLine("Email: ");
                        String phone = ConsoleUtil.readLine("Phone: ");
                        Member m = new Member(name, email, phone);
                        int id = memberDAO.addMember(m);
                        System.out.println("Member created with ID: " + id);
                    } else if ("b".equalsIgnoreCase(mch)) {
                        String q = ConsoleUtil.readLine("Search name: ");
                        var res = memberDAO.searchByName(q);
                        res.forEach(System.out::println);
                    }
                    break;
                case 3:
                    System.out.println("a) Issue book\nb) Return book");
                    String ich = ConsoleUtil.readLine("Choose: ");
                    if ("a".equalsIgnoreCase(ich)) {
                        int bookId = ConsoleUtil.readInt("Book ID: ");
                        int memberId = ConsoleUtil.readInt("Member ID: ");
                        int days = ConsoleUtil.readInt("Loan days: ");
                        boolean ok = issueDAO.issueBook(bookId, memberId, LocalDate.now().plusDays(days));
                        System.out.println(ok ? "Issued" : "Unable to issue (maybe already issued).");
                    } else if ("b".equalsIgnoreCase(ich)) {
                        int issueId = ConsoleUtil.readInt("Issue ID: ");
                        boolean ok = issueDAO.returnBook(issueId);
                        System.out.println(ok ? "Returned" : "Unable to return (check issue ID).");
                    }
                    break;
                default:
                    run = false;
            }
        }
        System.out.println("Goodbye!"); 
    }
}
