package app.command;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ArithmeticCommandInvoker {

    private final List<ArithmeticCommand> history = new ArrayList<>();

    public BigDecimal execute(ArithmeticCommand command) {
        BigDecimal result = command.execute();
        history.add(command);
        return result;
    }

    public ArithmeticCommand undo() {
        if (history.isEmpty()) {
            return null;
        }
        ArithmeticCommand command = history.remove(history.size() - 1);
        command.undo();
        return command;
    }

    public List<ArithmeticCommand> getHistory() {
        return history;
    }

    public void clear() {
        history.clear();
    }
}
