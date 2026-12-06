package app.model;

import java.math.BigDecimal;

public class CalculatorModel {

    private BigDecimal firstOperand = BigDecimal.ZERO;
    private BigDecimal secondOperand = BigDecimal.ZERO;
    private BigDecimal result = null;

    public BigDecimal getFirstOperand() {
        return firstOperand;
    }

    public BigDecimal getSecondOperand() {
        return secondOperand;
    }

    public BigDecimal getResult() {
        return result;
    }

    void setFirstOperand(BigDecimal value) {
        this.firstOperand = value == null ? BigDecimal.ZERO : value;
    }

    void setSecondOperand(BigDecimal value) {
        this.secondOperand = value == null ? BigDecimal.ZERO : value;
    }

    void setResult(BigDecimal value) {
        this.result = value;
    }
}
