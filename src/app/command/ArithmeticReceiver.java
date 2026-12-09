package app.command;

import java.math.BigDecimal;
import java.math.MathContext;

public class ArithmeticReceiver {

    private BigDecimal lastResult;

    public BigDecimal calculate(String symbol, BigDecimal left, BigDecimal right) {
        switch (symbol) {
            case "+":
                lastResult = left.add(right);
                break;
            case "-":
                lastResult = left.subtract(right);
                break;
            case "*":
                lastResult = left.multiply(right);
                break;
            case "/":
                if (right.signum() == 0) {
                    throw new ArithmeticException("Деление на ноль невозможно");
                }
                lastResult = left.divide(right, MathContext.DECIMAL128);
                break;
            default:
                throw new IllegalArgumentException("Неизвестная операция: " + symbol);
        }
        return lastResult;
    }

    public void undoLast() {
        lastResult = null;
    }
}
