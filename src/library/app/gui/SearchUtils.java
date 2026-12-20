package library.app.gui;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SearchUtils {

    private static final Logger log = LogManager.getLogger(SearchUtils.class);

    public static boolean matchesText(String value, String query) {
        if (value == null || query == null) {
            return false;
        }
        return value.toLowerCase().contains(query.toLowerCase());
    }

    public static boolean isNumericQueryValid(String query) {
        if (query == null) {
            return false;
        }
        String trimmed = query.trim();
        int index = operatorLength(trimmed);
        try {
            Integer.parseInt(trimmed.substring(index).trim());
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static boolean matchesNumber(int value, String query) {
        if (!isNumericQueryValid(query)) {
            log.warn("Числовой запрос '{}' не распознан", query);
            return false;
        }
        String trimmed = query.trim();
        int index = operatorLength(trimmed);
        String operator = trimmed.substring(0, index);
        int threshold = Integer.parseInt(trimmed.substring(index).trim());

        switch (operator) {
            case ">": return value > threshold;
            case "<": return value < threshold;
            case ">=": return value >= threshold;
            case "<=": return value <= threshold;
            default: return value == threshold;
        }
    }

    private static int operatorLength(String query) {
        if (query.startsWith(">=") || query.startsWith("<=")) {
            return 2;
        }
        if (query.startsWith(">") || query.startsWith("<") || query.startsWith("=")) {
            return 1;
        }
        return 0;
    }
}