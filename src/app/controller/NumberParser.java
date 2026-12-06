package app.controller;

import java.math.BigDecimal;
import java.math.MathContext;

public class NumberParser {

    public static BigDecimal parse(String text) {
        if (text == null) {
            throw InvalidInputException.notANumber("");
        }
        String cleaned = text.trim()
                .replace('\u00A0', ' ')
                .replace(" ", "")
                .replace(',', '.');

        if (cleaned.isEmpty()) {
            throw InvalidInputException.notANumber(text);
        }
        try {
            return new BigDecimal(cleaned, MathContext.UNLIMITED);
        } catch (NumberFormatException e) {
            throw InvalidInputException.notANumber(text);
        }
    }

    public static BigDecimal parseOrDefault(String text, BigDecimal fallback) {
        try {
            return parse(text);
        } catch (InvalidInputException e) {
            return fallback;
        }
    }

    public static String format(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        if (value.signum() == 0) {
            return "0";
        }
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() < 0) {
            stripped = stripped.setScale(0);
        }
        return stripped.toPlainString();
    }
}
