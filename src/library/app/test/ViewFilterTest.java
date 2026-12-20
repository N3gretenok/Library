package library.app.test;

import library.app.gui.ViewFilter;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

public class ViewFilterTest {

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса ViewFilter");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса ViewFilter");
    }

    @Test
    public void testMatchesGenreAll() {
        Assert.assertTrue(ViewFilter.matchesGenre("Роман", ViewFilter.ALL));
    }

    @Test
    public void testMatchesGenreEqual() {
        Assert.assertTrue(ViewFilter.matchesGenre("Роман", "Роман"));
    }

    @Test
    public void testMatchesGenreDifferent() {
        Assert.assertFalse(ViewFilter.matchesGenre("Роман", "Поэзия"));
    }

    @Test
    public void testMatchesGenreNullValue() {
        Assert.assertFalse(ViewFilter.matchesGenre(null, "Роман"));
    }

    @Test
    public void testMatchesGenreNullValueWithAll() {
        Assert.assertTrue(ViewFilter.matchesGenre(null, ViewFilter.ALL));
    }

    @Test
    public void testMatchesStatusAll() {
        Assert.assertTrue(ViewFilter.matchesStatus(true, ViewFilter.ALL));
    }

    @Test
    public void testMatchesStatusAvailable() {
        Assert.assertTrue(ViewFilter.matchesStatus(true, ViewFilter.AVAILABLE));
    }

    @Test
    public void testMatchesStatusAvailableMismatch() {
        Assert.assertFalse(ViewFilter.matchesStatus(true, ViewFilter.ISSUED));
    }

    @Test
    public void testMatchesStatusIssued() {
        Assert.assertTrue(ViewFilter.matchesStatus(false, ViewFilter.ISSUED));
    }

    @Test
    public void testMatchesStatusIssuedMismatch() {
        Assert.assertFalse(ViewFilter.matchesStatus(false, ViewFilter.AVAILABLE));
    }

    @Test
    public void testMatchesYearRangeNoBounds() {
        Assert.assertTrue(ViewFilter.matchesYearRange(1869, null, null));
    }

    @Test
    public void testMatchesYearRangeFromOnly() {
        Assert.assertTrue(ViewFilter.matchesYearRange(2025, 2000, null));
    }

    @Test
    public void testMatchesYearRangeFromOnlyBelow() {
        Assert.assertFalse(ViewFilter.matchesYearRange(1869, 2000, null));
    }

    @Test
    public void testMatchesYearRangeToOnly() {
        Assert.assertTrue(ViewFilter.matchesYearRange(1869, null, 1900));
    }

    @Test
    public void testMatchesYearRangeToOnlyAbove() {
        Assert.assertFalse(ViewFilter.matchesYearRange(2025, null, 1900));
    }

    @Test
    public void testMatchesYearRangeLowerBoundary() {
        Assert.assertTrue(ViewFilter.matchesYearRange(2000, 2000, 2025));
    }

    @Test
    public void testMatchesYearRangeUpperBoundary() {
        Assert.assertTrue(ViewFilter.matchesYearRange(2025, 2000, 2025));
    }

    @Test
    public void testMatchesYearRangeSingleYear() {
        Assert.assertTrue(ViewFilter.matchesYearRange(1869, 1869, 1869));
    }

    @Test
    public void testMatchesBorrowedStateAll() {
        Assert.assertTrue(ViewFilter.matchesBorrowedState(0, ViewFilter.ALL));
    }

    @Test
    public void testMatchesBorrowedStateWithBooks() {
        Assert.assertTrue(ViewFilter.matchesBorrowedState(3, ViewFilter.WITH_BOOKS));
    }

    @Test
    public void testMatchesBorrowedStateWithBooksZero() {
        Assert.assertFalse(ViewFilter.matchesBorrowedState(0, ViewFilter.WITH_BOOKS));
    }

    @Test
    public void testMatchesBorrowedStateWithoutBooks() {
        Assert.assertTrue(ViewFilter.matchesBorrowedState(0, ViewFilter.WITHOUT_BOOKS));
    }

    @Test
    public void testMatchesBorrowedStateWithoutBooksNonZero() {
        Assert.assertFalse(ViewFilter.matchesBorrowedState(2, ViewFilter.WITHOUT_BOOKS));
    }

    @Test
    public void testIsBoundValidEmpty() {
        Assert.assertTrue(ViewFilter.isBoundValid(""));
    }

    @Test
    public void testIsBoundValidNull() {
        Assert.assertTrue(ViewFilter.isBoundValid(null));
    }

    @Test
    public void testIsBoundValidNumber() {
        Assert.assertTrue(ViewFilter.isBoundValid(" 2025 "));
    }

    @Test
    public void testIsBoundValidLetters() {
        Assert.assertFalse(ViewFilter.isBoundValid("abc"));
    }

    @Test
    public void testParseBoundEmpty() {
        Assert.assertNull(ViewFilter.parseBound(""));
    }

    @Test
    public void testParseBoundNumber() {
        Assert.assertEquals(Integer.valueOf(2025), ViewFilter.parseBound(" 2025 "));
    }
}