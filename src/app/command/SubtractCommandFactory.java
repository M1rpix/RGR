package app.command;

import java.math.BigDecimal;

public class SubtractCommandFactory extends ArithmeticCommandFactory {

    @Override
    public String getSymbol() {
        return "-";
    }

    @Override
    public String getTitle() {
        return "Вычитание";
    }

    @Override
    protected AbstractArithmeticCommand createCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        return new SubtractCommand(receiver, left, right);
    }
}
