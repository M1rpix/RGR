package app.command;

import java.math.BigDecimal;

public class AddCommandFactory extends ArithmeticCommandFactory {

    @Override
    public String getSymbol() {
        return "+";
    }

    @Override
    public String getTitle() {
        return "Сложение";
    }

    @Override
    protected AbstractArithmeticCommand createCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        return new AddCommand(receiver, left, right);
    }
}
