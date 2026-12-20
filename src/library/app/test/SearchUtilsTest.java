package library.app.test;

import library.app.gui.SearchUtils;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

public class SearchUtilsTest {

    @BeforeClass
    public static void allTestsStarted() {
        System.out.println("Начало тестирования класса SearchUtils");
    }

    @AfterClass
    public static void allTestsFinished() {
        System.out.println("Конец тестирования класса SearchUtils");
    }

    @Test
    public void testMatchesTextSubstring() {
        Assert.assertTrue(SearchUtils.matchesText("Лев Толстой", "толст"));
    }

    @Test
    public void testMatchesTextIgnoreCase() {
        Assert.assertTrue(SearchUtils.matchesText("Лев Толстой", "ТОЛСТОЙ"));
    }

    @Test
    public void testMatchesTextNotFound() {
        Assert.assertFalse(SearchUtils.matchesText("Лев Толстой", "Достоевский"));
    }

    @Test
    public void testMatchesTextNullValue() {
        Assert.assertFalse(SearchUtils.matchesText(null, "толст"));
    }

    @Test
    public void testMatchesTextNullQuery() {
        Assert.assertFalse(SearchUtils.matchesText("Лев Толстой", null));
    }

    @Test
    public void testMatchesTextEmptyQuery() {
        Assert.assertTrue(SearchUtils.matchesText("Лев Толстой", ""));
    }

    @Test
    public void testIsNumericQueryValidPlainNumber() {
        Assert.assertTrue(SearchUtils.isNumericQueryValid("2025"));
    }

    @Test
    public void testIsNumericQueryValidGreater() {
        Assert.assertTrue(SearchUtils.isNumericQueryValid(">2000"));
    }

    @Test
    public void testIsNumericQueryValidGreaterOrEqual() {
        Assert.assertTrue(SearchUtils.isNumericQueryValid(">=2000"));
    }

    @Test
    public void testIsNumericQueryValidWithSpaces() {
        Assert.assertTrue(SearchUtils.isNumericQueryValid("  <= 1900  "));
    }

    @Test
    public void testIsNumericQueryValidLetters() {
        Assert.assertFalse(SearchUtils.isNumericQueryValid("abc"));
    }

    @Test
    public void testIsNumericQueryValidOperatorOnly() {
        Assert.assertFalse(SearchUtils.isNumericQueryValid(">"));
    }

    @Test
    public void testIsNumericQueryValidNull() {
        Assert.assertFalse(SearchUtils.isNumericQueryValid(null));
    }

    @Test
    public void testMatchesNumberExact() {
        Assert.assertTrue(SearchUtils.matchesNumber(2025, "2025"));
    }

    @Test
    public void testMatchesNumberExactMismatch() {
        Assert.assertFalse(SearchUtils.matchesNumber(2025, "2024"));
    }

    @Test
    public void testMatchesNumberExplicitEqual() {
        Assert.assertTrue(SearchUtils.matchesNumber(2025, "=2025"));
    }

    @Test
    public void testMatchesNumberGreater() {
        Assert.assertTrue(SearchUtils.matchesNumber(2025, ">2000"));
    }

    @Test
    public void testMatchesNumberGreaterFalse() {
        Assert.assertFalse(SearchUtils.matchesNumber(2000, ">2000"));
    }

    @Test
    public void testMatchesNumberLess() {
        Assert.assertTrue(SearchUtils.matchesNumber(1869, "<1900"));
    }

    @Test
    public void testMatchesNumberGreaterOrEqualBoundary() {
        Assert.assertTrue(SearchUtils.matchesNumber(2000, ">=2000"));
    }

    @Test
    public void testMatchesNumberLessOrEqualBoundary() {
        Assert.assertTrue(SearchUtils.matchesNumber(1900, "<=1900"));
    }

    @Test
    public void testMatchesNumberInvalidQuery() {
        Assert.assertFalse(SearchUtils.matchesNumber(2025, "abc"));
    }
}