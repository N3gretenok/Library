package library.app.gui;

public class ViewFilter {

    public static final String ALL = "Все";
    public static final String AVAILABLE = "Свободна";
    public static final String ISSUED = "Выдана";
    public static final String HAS_FREE = "Есть свободные";
    public static final String ALL_ISSUED = "Все выданы";
    public static final String WITH_BOOKS = "С книгами";
    public static final String WITHOUT_BOOKS = "Без книг";

    public static boolean matchesGenre(String genre, String selected) {
        if (ALL.equals(selected)) {
            return true;
        }
        return genre != null && genre.equals(selected);
    }

    public static boolean matchesStatus(boolean available, String selected) {
        if (ALL.equals(selected)) {
            return true;
        }
        return available ? AVAILABLE.equals(selected) : ISSUED.equals(selected);
    }

    public static boolean matchesAvailability(int availableCopies, int totalCopies, String selected) {
        if (HAS_FREE.equals(selected)) {
            return availableCopies > 0;
        }
        if (ALL_ISSUED.equals(selected)) {
            return totalCopies > 0 && availableCopies == 0;
        }
        return true;
    }

    public static boolean matchesYearRange(int year, Integer from, Integer to) {
        if (from != null && year < from) {
            return false;
        }
        return to == null || year <= to;
    }

    public static boolean matchesBorrowedState(int count, String selected) {
        if (WITH_BOOKS.equals(selected)) {
            return count > 0;
        }
        if (WITHOUT_BOOKS.equals(selected)) {
            return count == 0;
        }
        return true;
    }

    public static boolean isBoundValid(String text) {
        if (text == null || text.trim().isEmpty()) {
            return true;
        }
        try {
            Integer.parseInt(text.trim());
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static Integer parseBound(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return Integer.valueOf(text.trim());
    }
}