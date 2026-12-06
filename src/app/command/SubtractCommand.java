package app.command;

import java.math.BigDecimal;

public class SubtractCommand extends AbstractArithmeticCommand {

    public SubtractCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        super(receiver, ArithmeticReceiver.Operation.SUBTRACT, left, right);
    }
}
