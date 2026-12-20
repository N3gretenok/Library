package library.app.test;

import library.app.exceptions.LibraryException;
import library.app.exceptions.MaxBooksExceededException;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class MaxBooksExceededExceptionTest {

    private MaxBooksExceededException exception;

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса MaxBooksExceededException");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса MaxBooksExceededException");
    }

    @Before
    public void testStarted() {
        exception = new MaxBooksExceededException(5, 5);
    }

    @After
    public void testFinished() {
        exception = null;
    }

    @Test
    public void testGetCurrentCount() {
        Assert.assertEquals(5, exception.getCurrentCount());
    }

    @Test
    public void testGetMaxBooks() {
        Assert.assertEquals(5, exception.getMaxBooks());
    }

    @Test
    public void testGetMessage() {
        Assert.assertTrue(exception.getMessage().contains("5"));
    }

    @Test
    public void testMaxBooksExceededExceptionIsLibraryException() {
        Assert.assertTrue(exception instanceof LibraryException);
    }
}