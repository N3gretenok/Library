package library.app.test;

import library.app.exceptions.InvalidDataException;
import library.app.models.Book;
import library.app.models.Library;
import library.app.models.Reader;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class LibraryTest {

    private Library library;
    private Book book;
    private Reader reader;

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса Library");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса Library");
    }

    @Before
    public void testStarted() {
        library = new Library("Тестовая библиотека");
        book = new Book("B001", "Война и мир", "Лев Толстой", 1869, "Роман");
        reader = new Reader("2024001", "Иван", "Иванов");
    }

    @After
    public void testFinished() {
        library = null;
        book = null;
        reader = null;
    }

    @Test
    public void testGetName() {
        Assert.assertEquals("Тестовая библиотека", library.getName());
    }

    @Test(expected = InvalidDataException.class)
    public void testAddBookNull() throws InvalidDataException {
        library.addBook(null);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddBookEmptyTitle() throws InvalidDataException {
        book.setTitle("");
        library.addBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddBookShortCipher() throws InvalidDataException {
        book.setCipher("A");
        library.addBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddBookEmptyAuthor() throws InvalidDataException {
        book.setAuthor("");
        library.addBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddBookYearOutOfRange() throws InvalidDataException {
        book.setYear(999);
        library.addBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddReaderNull() throws InvalidDataException {
        library.addReader(null);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddReaderEmptySurname() throws InvalidDataException {
        reader.setSurname("");
        library.addReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testAddReaderShortCardNumber() throws InvalidDataException {
        reader.setStudentCardNumber("12");
        library.addReader(reader);
    }

    @Test
    public void testAddBookFieldName() {
        book.setTitle("");
        try {
            library.addBook(book);
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("title", e.getFieldName());
        }
    }

    @Test
    public void testAddReaderFieldName() {
        reader.setSurname("");
        try {
            library.addReader(reader);
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("surname", e.getFieldName());
        }
    }
    @Test(expected = InvalidDataException.class)
    public void testChangeBookCipherNull() throws Exception {
        library.changeBookCipher("B001", null);
    }

    @Test(expected = InvalidDataException.class)
    public void testChangeBookCipherEmpty() throws Exception {
        library.changeBookCipher("B001", "");
    }

    @Test(expected = InvalidDataException.class)
    public void testChangeBookCipherBlank() throws Exception {
        library.changeBookCipher("B001", "   ");
    }

    @Test(expected = InvalidDataException.class)
    public void testChangeBookCipherShort() throws Exception {
        library.changeBookCipher("B001", "A");
    }

    @Test
    public void testChangeBookCipherFieldName() {
        try {
            library.changeBookCipher("B001", "A");
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("cipher", e.getFieldName());
        } catch (Exception e) {
            Assert.fail("Неожиданное исключение: " + e);
        }
    }
}