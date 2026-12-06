package app.command;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.BinaryOperator;

public abstract class AbstractArithmeticCommand implements ArithmeticCommand, BinaryOperator<BigDecimal> {

    private final ArithmeticReceiver receiver;
    private final ArithmeticReceiver.Operation operation;
    private final BigDecimal left;
    private final BigDecimal right;
    private BigDecimal result;

    protected AbstractArithmeticCommand(ArithmeticReceiver receiver,
                                        ArithmeticReceiver.Operation operation,
                                        BigDecimal left,
                                        BigDecimal right) {
        this.receiver = Objects.requireNonNull(receiver);
        this.operation = Objects.requireNonNull(operation);
        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
    }

    @Override
    public String getName() {
        return operation.getSymbol();
    }

    public ArithmeticReceiver.Operation getOperation() {
        return operation;
    }

    public BigDecimal getLeft() {
        return left;
    }

    public BigDecimal getRight() {
        return right;
    }

    public BigDecimal getResult() {
        return result;
    }

    @Override
    public BigDecimal execute() {
        result = receiver.execute(operation, left, right);
        return result;
    }

    @Override
    public void undo() {
        if (receiver.undoLast()) {
            result = null;
        }
    }

    @Override
    public BigDecimal apply(BigDecimal x, BigDecimal y) {
        return ArithmeticReceiver.calculate(operation, x, y);
    }

    public String getDescription() {
        return left.stripTrailingZeros().toPlainString()
                + " " + getName() + " "
                + right.stripTrailingZeros().toPlainString();
    }

    @Override
    public String toString() {
        return operation.getTitle() + " " + getDescription();
    }
}
