package app.command;

import java.math.BigDecimal;

public class MultiplyCommand extends AbstractArithmeticCommand {

    public MultiplyCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        super(receiver, ArithmeticReceiver.Operation.MULTIPLY, left, right);
    }
}
