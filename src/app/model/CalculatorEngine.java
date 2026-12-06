package app.model;

import java.math.BigDecimal;

public class CalculatorEngine {

    private final CalculatorModel model = new CalculatorModel();

    public BigDecimal getFirstOperand() {
        return model.getFirstOperand();
    }

    public BigDecimal getSecondOperand() {
        return model.getSecondOperand();
    }

    public BigDecimal getResult() {
        return model.getResult();
    }

    public void updateOperands(BigDecimal first, BigDecimal second) {
        model.setFirstOperand(first);
        model.setSecondOperand(second);
        model.setResult(null);
    }

    public void showResult(BigDecimal value) {
        model.setResult(value);
    }

    public void resultToFirstOperand() {
        if (model.getResult() != null) {
            model.setFirstOperand(model.getResult());
        }
    }

    public void resultToSecondOperand() {
        if (model.getResult() != null) {
            model.setSecondOperand(model.getResult());
        }
    }

    public void swapOperands() {
        BigDecimal first = model.getFirstOperand();
        model.setFirstOperand(model.getSecondOperand());
        model.setSecondOperand(first);
    }

    public void reset() {
        model.setFirstOperand(BigDecimal.ZERO);
        model.setSecondOperand(BigDecimal.ZERO);
        model.setResult(null);
    }
}
