package app.command;

import java.math.BigDecimal;

public class MultiplyCommand implements ArithmeticCommand {

    private final ArithmeticReceiver receiver;
    private final BigDecimal left;
    private final BigDecimal right;

    public MultiplyCommand(ArithmeticReceiver receiver, BigDecimal left, BigDecimal right) {
        this.receiver = receiver;
        this.left = left;
        this.right = right;
    }

    @Override
    public String getSymbol() {
        return "*";
    }

    @Override
    public BigDecimal execute() {
        return receiver.calculate("*", left, right);
    }

    @Override
    public void undo() {
        receiver.undoLast();
    }
}
