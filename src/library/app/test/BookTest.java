package library.app.test;

import library.app.models.Book;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class BookTest {

    private Book book;

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса Book");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса Book");
    }

    @Before
    public void testStarted() {
        book = new Book("B001", "Война и мир", "Лев Толстой", 1869, "Роман");
    }

    @After
    public void testFinished() {
        book = null;
    }

    private Book createBook(int copies) {
        return new Book("B002", "Тихий Дон", "Михаил Шолохов", 1940, "Роман-эпопея", copies);
    }

    @Test
    public void testGetCipher() {
        Assert.assertEquals("B001", book.getCipher());
    }

    @Test
    public void testGetTitle() {
        Assert.assertEquals("Война и мир", book.getTitle());
    }

    @Test
    public void testGetAuthor() {
        Assert.assertEquals("Лев Толстой", book.getAuthor());
    }

    @Test
    public void testGetYear() {
        Assert.assertEquals(1869, book.getYear());
    }

    @Test
    public void testGetGenre() {
        Assert.assertEquals("Роман", book.getGenre());
    }

    @Test
    public void testGetTotalCopies() {
        Assert.assertEquals(1, book.getTotalCopies());
    }

    @Test
    public void testGetAvailableCopies() {
        Assert.assertEquals(1, book.getAvailableCopies());
    }

    @Test
    public void testGetIssuedCopies() {
        Assert.assertEquals(0, book.getIssuedCopies());
    }

    @Test
    public void testIsAvailable() {
        Assert.assertTrue(book.isAvailable());
    }

    @Test
    public void testSetCipher() {
        book.setCipher("B999");
        Assert.assertEquals("B999", book.getCipher());
    }

    @Test
    public void testSetTitle() {
        book.setTitle("Анна Каренина");
        Assert.assertEquals("Анна Каренина", book.getTitle());
    }

    @Test
    public void testSetAuthor() {
        book.setAuthor("Алексей Толстой");
        Assert.assertEquals("Алексей Толстой", book.getAuthor());
    }

    @Test
    public void testSetYear() {
        book.setYear(1877);
        Assert.assertEquals(1877, book.getYear());
    }

    @Test
    public void testSetGenre() {
        book.setGenre("Поэзия");
        Assert.assertEquals("Поэзия", book.getGenre());
    }

    @Test
    public void testSetTotalCopies() {
        book.setTotalCopies(5);
        Assert.assertEquals(5, book.getTotalCopies());
    }

    @Test
    public void testSetAvailableCopies() {
        book.setAvailableCopies(0);
        Assert.assertEquals(0, book.getAvailableCopies());
    }

    @Test
    public void testBookDefaultConstructor() {
        Book empty = new Book();
        Assert.assertNull(empty.getCipher());
    }

    @Test
    public void testConstructorWithCopiesTotal() {
        Book multi = createBook(3);
        Assert.assertEquals(3, multi.getTotalCopies());
    }

    @Test
    public void testConstructorWithCopiesAvailable() {
        Book multi = createBook(3);
        Assert.assertEquals(3, multi.getAvailableCopies());
    }

    @Test
    public void testIssueCopy() {
        book.issueCopy();
        Assert.assertEquals(0, book.getAvailableCopies());
    }

    @Test
    public void testIssueCopyIssuedCount() {
        book.issueCopy();
        Assert.assertEquals(1, book.getIssuedCopies());
    }

    @Test
    public void testIssueCopyMultiple() {
        Book multi = createBook(3);
        multi.issueCopy();
        multi.issueCopy();
        Assert.assertEquals(1, multi.getAvailableCopies());
    }

    @Test
    public void testIsAvailableAfterIssue() {
        book.issueCopy();
        Assert.assertFalse(book.isAvailable());
    }

    @Test
    public void testIsAvailableWithRemainingCopies() {
        Book multi = createBook(3);
        multi.issueCopy();
        Assert.assertTrue(multi.isAvailable());
    }

    @Test
    public void testReturnCopy() {
        book.issueCopy();
        book.returnCopy();
        Assert.assertEquals(1, book.getAvailableCopies());
    }

    @Test
    public void testReturnCopyIssuedCount() {
        book.issueCopy();
        book.returnCopy();
        Assert.assertEquals(0, book.getIssuedCopies());
    }

    @Test(expected = IllegalStateException.class)
    public void testIssueCopyAtZeroThrows() {
        book.issueCopy();
        book.issueCopy();
    }

    @Test(expected = IllegalStateException.class)
    public void testReturnCopyAtFullThrows() {
        book.returnCopy();
    }

    @Test
    public void testToString() {
        Assert.assertTrue(book.toString().contains("B001"));
    }

    @Test
    public void testToStringCopies() {
        Assert.assertTrue(book.toString().contains("свободно 1 из 1"));
    }

    @Test
    public void testToStringAfterIssue() {
        book.issueCopy();
        Assert.assertTrue(book.toString().contains("свободно 0 из 1"));
    }

    @Test
    public void testMatchesDescriptionSame() {
        Book twin = new Book("B999", "Война и мир", "Лев Толстой", 1869, "Роман");
        Assert.assertTrue(book.matchesDescription(twin));
    }

    @Test
    public void testMatchesDescriptionDifferentTitle() {
        Book other = new Book("B001", "Анна Каренина", "Лев Толстой", 1869, "Роман");
        Assert.assertFalse(book.matchesDescription(other));
    }

    @Test
    public void testMatchesDescriptionDifferentYear() {
        Book other = new Book("B001", "Война и мир", "Лев Толстой", 1877, "Роман");
        Assert.assertFalse(book.matchesDescription(other));
    }

    @Test
    public void testMatchesDescriptionNullGenreVsEmpty() {
        Book withNull = new Book("B001", "Война и мир", "Лев Толстой", 1869, null);
        Book withEmpty = new Book("B001", "Война и мир", "Лев Толстой", 1869, "  ");
        Assert.assertTrue(withNull.matchesDescription(withEmpty));
    }

    @Test
    public void testMatchesDescriptionIgnoresCipherAndCopies() {
        Book other = new Book("B777", "Война и мир", "Лев Толстой", 1869, "Роман", 5);
        Assert.assertTrue(book.matchesDescription(other));
    }

    @Test
    public void testMatchesDescriptionNullOther() {
        Assert.assertFalse(book.matchesDescription(null));
    }
}