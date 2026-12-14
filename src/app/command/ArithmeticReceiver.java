package app.command;

import java.math.BigDecimal;
import java.math.MathContext;

public class ArithmeticReceiver {

    private BigDecimal lastResult;

    public BigDecimal add(BigDecimal left, BigDecimal right) {
        lastResult = left.add(right);
        return lastResult;
    }

    public BigDecimal subtract(BigDecimal left, BigDecimal right) {
        lastResult = left.subtract(right);
        return lastResult;
    }

    public BigDecimal multiply(BigDecimal left, BigDecimal right) {
        lastResult = left.multiply(right);
        return lastResult;
    }

    public BigDecimal divide(BigDecimal left, BigDecimal right) {
        if (right.signum() == 0) {
            throw new ArithmeticException("Деление на ноль невозможно");
        }
        lastResult = left.divide(right, MathContext.DECIMAL128);
        return lastResult;
    }

    public void undoLast() {
        lastResult = null;
    }
}
