package app.command;

import java.math.BigDecimal;

public class DivideCommand extends AbstractArithmeticCommand {

    public DivideCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        super(receiver, ArithmeticReceiver.Operation.DIVIDE, left, right);
    }
}
