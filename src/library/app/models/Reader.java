package library.app.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "readers")
public class Reader {

    public static final int MAX_BOOKS = 5;

    @Id
    @Column(name = "student_card_number", unique = true, nullable = false)
    private String studentCardNumber;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "surname", nullable = false)
    private String surname;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "reader_books",
            joinColumns = @JoinColumn(name = "reader_card"),
            inverseJoinColumns = @JoinColumn(name = "book_id"))
    private List<Book> borrowedBooks = new ArrayList<>();

    public Reader(String studentCardNumber, String name, String surname) {
        this.studentCardNumber = studentCardNumber;
        this.name = name;
        this.surname = surname;
    }

    public Reader() {
    }

    public String getStudentCardNumber() {
        return studentCardNumber;
    }

    public void setStudentCardNumber(String studentCardNumber) {
        this.studentCardNumber = studentCardNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public List<Book> getBorrowedBooks() {
        return borrowedBooks;
    }

    public int getBorrowedCount() {
        return borrowedBooks.size();
    }

    public boolean canBorrowMore() {
        return borrowedBooks.size() < MAX_BOOKS;
    }

    public void addBook(Book book) {
        borrowedBooks.add(book);
    }

    public void removeBook(Book book) {
        borrowedBooks.remove(book);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Читатель ").append(studentCardNumber).append(": ")
                .append(getSurname()).append(" ").append(getName())
                .append(" (Взято книг: ").append(getBorrowedCount())
                .append("/").append(MAX_BOOKS).append(")\n");
        if (!borrowedBooks.isEmpty()) {
            for (Book b : borrowedBooks) {
                sb.append("    - ").append(b.getCipher()).append(" \"")
                        .append(b.getTitle()).append("\"\n");
            }
        } else {
            sb.append("    (нет выданных книг)\n");
        }
        return sb.toString();
    }
}