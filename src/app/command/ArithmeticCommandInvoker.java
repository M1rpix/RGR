package app.command;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ArithmeticCommandInvoker {

    private static final int HISTORY_LIMIT = 50;

    private final List<ArithmeticCommand> history = new ArrayList<>();

    public BigDecimal runCommand(ArithmeticCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Команда не выбрана");
        }
        BigDecimal result = command.execute();
        history.add(command);
        if (history.size() > HISTORY_LIMIT) {
            history.remove(0);
        }
        return result;
    }

    public ArithmeticCommand undoLastCommand() {
        if (history.isEmpty()) {
            return null;
        }
        ArithmeticCommand command = history.remove(history.size() - 1);
        command.undo();
        return command;
    }

    public boolean hasCommands() {
        return !history.isEmpty();
    }

    public ArithmeticCommand getLastExecuted() {
        return history.isEmpty() ? null : history.get(history.size() - 1);
    }

    public int getHistorySize() {
        return history.size();
    }

    public List<ArithmeticCommand> getHistory() {
        return List.copyOf(history);
    }

    public void clearHistory() {
        history.clear();
    }
}
