package library.app.test;

import library.app.exceptions.InvalidDataException;
import library.app.gui.BookValidator;
import library.app.models.Book;
import library.app.models.Reader;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class BookValidatorTest {

    private Book book;
    private Reader reader;

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса BookValidator");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса BookValidator");
    }

    @Before
    public void testStarted() {
        book = new Book("B001", "Война и мир", "Лев Толстой", 1869, "Роман");
        reader = new Reader("2024001", "Иван", "Иванов");
    }

    @After
    public void testFinished() {
        book = null;
        reader = null;
    }

    @Test
    public void testValidateBook() {
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Корректная книга не должна вызывать исключение");
        }
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookNull() throws InvalidDataException {
        BookValidator.validateBook(null);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookNullCipher() throws InvalidDataException {
        book.setCipher(null);
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookEmptyCipher() throws InvalidDataException {
        book.setCipher("");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookBlankCipher() throws InvalidDataException {
        book.setCipher("   ");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookShortCipher() throws InvalidDataException {
        book.setCipher("A");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookNullTitle() throws InvalidDataException {
        book.setTitle(null);
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookEmptyTitle() throws InvalidDataException {
        book.setTitle("");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookNullAuthor() throws InvalidDataException {
        book.setAuthor(null);
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookEmptyAuthor() throws InvalidDataException {
        book.setAuthor("");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookYearBelowRange() throws InvalidDataException {
        book.setYear(999);
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookYearAboveRange() throws InvalidDataException {
        book.setYear(2101);
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookYearNegative() throws InvalidDataException {
        book.setYear(-1);
        BookValidator.validateBook(book);
    }

    @Test
    public void testValidateBookYearLowerBound() {
        book.setYear(1800);
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Год 1800 входит в допустимый диапазон");
        }
    }

    @Test
    public void testValidateBookYearUpperBound() {
        book.setYear(2026);
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Год 2026 входит в допустимый диапазон");
        }
    }

    @Test
    public void testValidateBookNullGenre() {
        book.setGenre(null);
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Жанр может отсутствовать");
        }
    }

    @Test
    public void testValidateBookFieldName() {
        book.setTitle("");
        try {
            BookValidator.validateBook(book);
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("title", e.getFieldName());
        }
    }

    @Test
    public void testValidateReader() {
        try {
            BookValidator.validateReader(reader);
        } catch (InvalidDataException e) {
            Assert.fail("Корректный читатель не должен вызывать исключение");
        }
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderNull() throws InvalidDataException {
        BookValidator.validateReader(null);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderNullCardNumber() throws InvalidDataException {
        reader.setStudentCardNumber(null);
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderEmptyCardNumber() throws InvalidDataException {
        reader.setStudentCardNumber("");
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderShortCardNumber() throws InvalidDataException {
        reader.setStudentCardNumber("12");
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderNullName() throws InvalidDataException {
        reader.setName(null);
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderEmptyName() throws InvalidDataException {
        reader.setName("");
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderShortName() throws InvalidDataException {
        reader.setName("И");
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderNullSurname() throws InvalidDataException {
        reader.setSurname(null);
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderEmptySurname() throws InvalidDataException {
        reader.setSurname("");
        BookValidator.validateReader(reader);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateReaderShortSurname() throws InvalidDataException {
        reader.setSurname("И");
        BookValidator.validateReader(reader);
    }

    @Test
    public void testValidateReaderFieldName() {
        reader.setSurname("");
        try {
            BookValidator.validateReader(reader);
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("surname", e.getFieldName());
        }
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookAuthorDigitsOnly() throws InvalidDataException {
        book.setAuthor("12345");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookAuthorNoLetters() throws InvalidDataException {
        book.setAuthor("123 456 !!!");
        BookValidator.validateBook(book);
    }

    @Test
    public void testValidateBookAuthorWithLettersAndDigits() {
        book.setAuthor("Толстой 2");
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Автор с буквами и цифрами допустим");
        }
    }

    @Test
    public void testValidateBookAuthorLatin() {
        book.setAuthor("Tolkien");
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Латинские буквы должны распознаваться");
        }
    }

    @Test
    public void testValidateBookAuthorFieldName() {
        book.setAuthor("777");
        try {
            BookValidator.validateBook(book);
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("author", e.getFieldName());
        }
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookGenreWithDigit() throws InvalidDataException {
        book.setGenre("Роман2");
        BookValidator.validateBook(book);
    }

    @Test(expected = InvalidDataException.class)
    public void testValidateBookGenreDigitsOnly() throws InvalidDataException {
        book.setGenre("2020");
        BookValidator.validateBook(book);
    }

    @Test
    public void testValidateBookGenreWithoutDigits() {
        book.setGenre("Научная фантастика");
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Жанр без цифр допустим");
        }
    }

    @Test
    public void testValidateBookGenreWithHyphen() {
        book.setGenre("Роман-эпопея");
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException e) {
            Assert.fail("Дефис в названии жанра допустим");
        }
    }

    @Test
    public void testValidateBookGenreFieldName() {
        book.setGenre("Фантастика 2");
        try {
            BookValidator.validateBook(book);
            Assert.fail("Ожидалось исключение InvalidDataException");
        } catch (InvalidDataException e) {
            Assert.assertEquals("genre", e.getFieldName());
        }
    }
}