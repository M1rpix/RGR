package app.controller;

public class CalculatorViewModel {

    private final String firstOperand;
    private final String secondOperand;
    private final String result;

    public CalculatorViewModel(String firstOperand, String secondOperand, String result) {
        this.firstOperand = firstOperand;
        this.secondOperand = secondOperand;
        this.result = result;
    }

    public String getFirstOperand() {
        return firstOperand;
    }

    public String getSecondOperand() {
        return secondOperand;
    }

    public String getResult() {
        return result;
    }
}
