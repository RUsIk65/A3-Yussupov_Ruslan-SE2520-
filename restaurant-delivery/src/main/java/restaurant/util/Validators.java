package restaurant.util;

import restaurant.exceptions.InvalidInputException;

import java.math.BigDecimal;

public final class Validators {
    private Validators() {}

    public static void requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(message);
        }
    }

    public static void requirePositiveInt(int value, String message) {
        if (value <= 0) {
            throw new InvalidInputException(message);
        }
    }

    public static void requirePositiveMoney(BigDecimal value, String message) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException(message);
        }
    }
}
