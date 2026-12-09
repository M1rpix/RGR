package app.command;

import java.math.BigDecimal;

public interface ArithmeticCommand {

    String getSymbol();

    BigDecimal execute();

    void undo();
}
