package app.command;

import java.math.BigDecimal;

public class MultiplyCommandFactory extends ArithmeticCommandFactory {

    @Override
    public String getSymbol() {
        return "*";
    }

    @Override
    public String getTitle() {
        return "Умножение";
    }

    @Override
    protected AbstractArithmeticCommand createCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        return new MultiplyCommand(receiver, left, right);
    }
}
