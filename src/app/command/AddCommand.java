package app.command;

import java.math.BigDecimal;

public class AddCommand extends AbstractArithmeticCommand {

    public AddCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        super(receiver, ArithmeticReceiver.Operation.ADD, left, right);
    }
}
