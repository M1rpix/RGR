package app.command;

import java.math.BigDecimal;

public interface ArithmeticCommand {

    String getName();

    BigDecimal execute();

    void undo();
}
