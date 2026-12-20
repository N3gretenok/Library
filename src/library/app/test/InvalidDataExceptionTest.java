package library.app.test;

import library.app.exceptions.InvalidDataException;
import library.app.exceptions.LibraryException;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class InvalidDataExceptionTest {

    private InvalidDataException exception;

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса InvalidDataException");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса InvalidDataException");
    }

    @Before
    public void testStarted() {
        exception = new InvalidDataException("year", "вне диапазона");
    }

    @After
    public void testFinished() {
        exception = null;
    }

    @Test
    public void testGetFieldName() {
        Assert.assertEquals("year", exception.getFieldName());
    }

    @Test
    public void testGetMessageFieldName() {
        Assert.assertTrue(exception.getMessage().contains("year"));
    }

    @Test
    public void testGetMessageReason() {
        Assert.assertTrue(exception.getMessage().contains("вне диапазона"));
    }

    @Test
    public void testInvalidDataExceptionIsLibraryException() {
        Assert.assertTrue(exception instanceof LibraryException);
    }
}