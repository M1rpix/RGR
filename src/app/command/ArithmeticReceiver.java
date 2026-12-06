package app.command;

import java.math.BigDecimal;
import java.util.Objects;

public class ArithmeticReceiver {

    public enum Operation {
        ADD("+", "Сложение"),
        SUBTRACT("-", "Вычитание"),
        MULTIPLY("*", "Умножение"),
        DIVIDE("/", "Деление");

        private final String symbol;
        private final String title;

        Operation(String symbol, String title) {
            this.symbol = symbol;
            this.title = title;
        }

        public String getSymbol() {
            return symbol;
        }

        public String getTitle() {
            return title;
        }
    }

    private Operation lastOperation;
    private BigDecimal lastLeft;
    private BigDecimal lastRight;
    private BigDecimal lastResult;

    public BigDecimal execute(Operation operation, BigDecimal left, BigDecimal right) {
        Objects.requireNonNull(operation);
        Objects.requireNonNull(left);
        Objects.requireNonNull(right);

        BigDecimal result = calculate(operation, left, right);
        lastOperation = operation;
        lastLeft = left;
        lastRight = right;
        lastResult = result;
        return result;
    }

    public boolean undoLast() {
        if (lastOperation == null) {
            return false;
        }
        lastOperation = null;
        lastLeft = null;
        lastRight = null;
        lastResult = null;
        return true;
    }

    public boolean hasUndoableAction() {
        return lastOperation != null;
    }

    public String getLastActionDescription() {
        if (lastOperation == null) {
            return null;
        }
        return lastLeft.stripTrailingZeros().toPlainString()
                + " " + lastOperation.getSymbol()
                + " " + lastRight.stripTrailingZeros().toPlainString()
                + " = " + lastResult.stripTrailingZeros().toPlainString();
    }

    public static BigDecimal calculate(Operation operation, BigDecimal left, BigDecimal right) {
        switch (operation) {
            case ADD:
                return left.add(right);
            case SUBTRACT:
                return left.subtract(right);
            case MULTIPLY:
                return left.multiply(right);
            case DIVIDE:
                if (right.signum() == 0) {
                    throw new ArithmeticException("Деление на ноль невозможно");
                }
                return left.divide(right, java.math.MathContext.DECIMAL128);
            default:
                throw new IllegalArgumentException("Неизвестная операция: " + operation);
        }
    }
}
