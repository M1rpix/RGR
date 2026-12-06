package app.controller;

import java.math.BigDecimal;

public class InvalidInputException extends RuntimeException {

    public InvalidInputException(String message) {
        super(message);
    }

    public static InvalidInputException notANumber(String text) {
        return new InvalidInputException("«" + text + "» — не число");
    }
}
