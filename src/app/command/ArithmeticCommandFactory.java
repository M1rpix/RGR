package app.command;

import java.math.BigDecimal;

public abstract class ArithmeticCommandFactory {

    public abstract String getSymbol();

    public abstract String getTitle();

    public ArithmeticCommand create(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        return createCommand(receiver, left, right);
    }

    protected abstract AbstractArithmeticCommand createCommand(ArithmeticReceiver receiver,
                                                               BigDecimal left,
                                                               BigDecimal right);
}
