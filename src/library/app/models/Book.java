package library.app.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "cipher", unique = true, nullable = false)
    private String cipher;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "author")
    private String author;

    @Column(name = "year", nullable = false)
    private int year;

    @Column(name = "genre")
    private String genre;

    @Column(name = "total_copies", nullable = false)
    private int totalCopies;

    @Column(name = "available_copies", nullable = false)
    private int availableCopies;

    public Book() {
    }

    public Book(String cipher, String title, String author, int year, String genre) {
        this(cipher, title, author, year, genre, 1);
    }

    public Book(String cipher, String title, String author, int year, String genre, int totalCopies) {
        this.cipher = cipher;
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public int getId() {
        return id;
    }

    public String getCipher() {
        return cipher;
    }

    public void setCipher(String cipher) {
        this.cipher = cipher;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public int getIssuedCopies() {
        return totalCopies - availableCopies;
    }

    public void issueCopy() {
        if (availableCopies <= 0) {
            throw new IllegalStateException(
                    "Счётчик доступных экземпляров уже равен нулю: " + cipher);
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException(
                    "Счётчик доступных экземпляров уже равен общему числу: " + cipher);
        }
        availableCopies++;
    }

    public boolean matchesDescription(Book other) {
        if (other == null) {
            return false;
        }
        return normalize(title).equals(normalize(other.title))
                && normalize(author).equals(normalize(other.author))
                && year == other.year
                && normalize(genre).equals(normalize(other.genre));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    @Override
    public String toString() {
        return "Шифр: " + cipher + " | \"" + title + "\" — " + author +
                " (" + year + ", " + genre + ")" +
                " [свободно " + availableCopies + " из " + totalCopies + "]";
    }
}