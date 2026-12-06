package app.command;

import java.math.BigDecimal;

public class DivideCommandFactory extends ArithmeticCommandFactory {

    @Override
    public String getSymbol() {
        return "/";
    }

    @Override
    public String getTitle() {
        return "Деление";
    }

    @Override
    protected AbstractArithmeticCommand createCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        return new DivideCommand(receiver, left, right);
    }
}
