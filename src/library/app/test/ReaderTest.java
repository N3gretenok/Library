package library.app.test;

import library.app.models.Book;
import library.app.models.Reader;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class ReaderTest {

    private Reader reader;

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса Reader");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса Reader");
    }

    @Before
    public void testStarted() {
        reader = new Reader("2024-001", "Иван", "Иванов");
    }

    @After
    public void testFinished() {
        reader = null;
    }

    private Book createBook(int index) {
        return new Book("B00" + index, "Книга " + index, "Автор", 2000, "Жанр");
    }

    private void fillToLimit() {
        for (int i = 1; i <= Reader.MAX_BOOKS; i++) {
            reader.addBook(createBook(i));
        }
    }

    @Test
    public void testGetStudentCardNumber() {
        Assert.assertEquals("2024-001", reader.getStudentCardNumber());
    }

    @Test
    public void testGetName() {
        Assert.assertEquals("Иван", reader.getName());
    }

    @Test
    public void testGetSurname() {
        Assert.assertEquals("Иванов", reader.getSurname());
    }

    @Test
    public void testGetBorrowedCount() {
        Assert.assertEquals(0, reader.getBorrowedCount());
    }

    @Test
    public void testGetBorrowedBooks() {
        Assert.assertTrue(reader.getBorrowedBooks().isEmpty());
    }

    @Test
    public void testCanBorrowMore() {
        Assert.assertTrue(reader.canBorrowMore());
    }

    @Test
    public void testAddBook() {
        reader.addBook(createBook(1));
        Assert.assertEquals(1, reader.getBorrowedCount());
    }

    @Test
    public void testAddBookContains() {
        Book book = createBook(1);
        reader.addBook(book);
        Assert.assertTrue(reader.getBorrowedBooks().contains(book));
    }

    @Test
    public void testRemoveBook() {
        Book book = createBook(1);
        reader.addBook(book);
        reader.removeBook(book);
        Assert.assertEquals(0, reader.getBorrowedCount());
    }

    @Test
    public void testRemoveBookNotContains() {
        Book book = createBook(1);
        reader.addBook(book);
        reader.removeBook(book);
        Assert.assertFalse(reader.getBorrowedBooks().contains(book));
    }

    @Test
    public void testMaxBooks() {
        Assert.assertEquals(5, Reader.MAX_BOOKS);
    }

    @Test
    public void testGetBorrowedCountAtLimit() {
        fillToLimit();
        Assert.assertEquals(Reader.MAX_BOOKS, reader.getBorrowedCount());
    }

    @Test
    public void testCanBorrowMoreAtLimit() {
        fillToLimit();
        Assert.assertFalse(reader.canBorrowMore());
    }

    @Test
    public void testCanBorrowMoreBelowLimit() {
        for (int i = 1; i <= Reader.MAX_BOOKS - 1; i++) {
            reader.addBook(createBook(i));
        }
        Assert.assertTrue(reader.canBorrowMore());
    }

    @Test
    public void testCanBorrowMoreAfterReturn() {
        fillToLimit();
        reader.removeBook(reader.getBorrowedBooks().get(0));
        Assert.assertTrue(reader.canBorrowMore());
    }

    @Test
    public void testSetStudentCardNumber() {
        reader.setStudentCardNumber("2025-777");
        Assert.assertEquals("2025-777", reader.getStudentCardNumber());
    }

    @Test
    public void testSetName() {
        reader.setName("Пётр");
        Assert.assertEquals("Пётр", reader.getName());
    }

    @Test
    public void testSetSurname() {
        reader.setSurname("Петров");
        Assert.assertEquals("Петров", reader.getSurname());
    }

    @Test
    public void testReaderDefaultConstructor() {
        Reader empty = new Reader();
        Assert.assertNull(empty.getStudentCardNumber());
    }

    @Test
    public void testToString() {
        Assert.assertTrue(reader.toString().contains("2024-001"));
    }

    @Test
    public void testToStringWithoutBooks() {
        Assert.assertTrue(reader.toString().contains("нет выданных книг"));
    }

    @Test
    public void testToStringWithBooks() {
        reader.addBook(createBook(1));
        Assert.assertTrue(reader.toString().contains("Книга 1"));
    }
}