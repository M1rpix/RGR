package app.model;

import java.math.BigDecimal;

public class CalculatorModel {

    private BigDecimal first = BigDecimal.ZERO;
    private BigDecimal second = BigDecimal.ZERO;
    private BigDecimal result = null;

    public BigDecimal getFirst() {
        return first;
    }

    public BigDecimal getSecond() {
        return second;
    }

    public BigDecimal getResult() {
        return result;
    }

    public void setOperands(BigDecimal first, BigDecimal second) {
        this.first = first;
        this.second = second;
        this.result = null;
    }

    public void setResult(BigDecimal result) {
        this.result = result;
    }

    public void swap() {
        BigDecimal temp = first;
        first = second;
        second = temp;
    }

    public void reset() {
        setOperands(BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
