package service;

public class Validator {

    public static String requireText(String s, String field) throws ValidationException {
        if (s == null || s.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty");
        }
        return s.trim();
    }

    public static int parseId(String s) throws ValidationException {
        return parsePositiveInt(s, "ID");
    }

    public static int parsePositiveInt(String s, String field) throws ValidationException {
        String text = requireText(s, field);
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number");
        }
        if (value <= 0) {
            throw new ValidationException(field + " must be a positive number");
        }
        return value;
    }

    public static double parseNonNegative(String s, String field) throws ValidationException {
        String text = requireText(s, field);
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new ValidationException(field + " must be a valid number");
        }
        if (value < 0) {
            throw new ValidationException(field + " cannot be negative");
        }
        return value;
    }
}
