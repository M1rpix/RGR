package app.controller;

import app.command.ArithmeticCommand;
import app.command.ArithmeticCommandInvoker;
import app.command.ArithmeticReceiver;
import app.command.AddCommand;
import app.command.DivideCommand;
import app.command.MultiplyCommand;
import app.command.SubtractCommand;
import app.model.CalculatorModel;
import app.view.MainView;

import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.util.List;

public class CalculatorController {

    private static CalculatorController instance;

    private final CalculatorModel model = new CalculatorModel();
    private final ArithmeticReceiver receiver = new ArithmeticReceiver();
    private final ArithmeticCommandInvoker invoker = new ArithmeticCommandInvoker();

    private MainView view;
    private ArithmeticCommand lastCommand;

    private CalculatorController() {
    }

    public static CalculatorController getInstance() {
        if (instance == null) {
            instance = new CalculatorController();
        }
        return instance;
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            view = new MainView();
            view.onAnyButton(this::onButtonClicked);
            view.setVisible(true);
            updateView("Готов к работе");
        });
    }

    public void onButtonClicked(String action) {
        if ("+".equals(action)) {
            add();
        } else if ("-".equals(action)) {
            subtract();
        } else if ("*".equals(action)) {
            multiply();
        } else if ("/".equals(action)) {
            divide();
        } else if ("=".equals(action)) {
            repeat();
        } else if ("undo".equals(action)) {
            undo();
        } else if ("reset".equals(action)) {
            reset();
        } else if ("swap".equals(action)) {
            swap();
        } else if ("toFirst".equals(action)) {
            toFirst();
        } else if ("toSecond".equals(action)) {
            toSecond();
        }
    }

    private void add() {
        try {
            prepare();
            ArithmeticCommand command = new AddCommand(receiver, model.getFirst(), model.getSecond());
            executeCommand(command);
        } catch (ArithmeticException e) {
            updateView("Ошибка: " + e.getMessage());
        } catch (NumberFormatException e) {
            updateView("Ошибка: " + e.getMessage());
        }
    }

    private void subtract() {
        try {
            prepare();
            ArithmeticCommand command = new SubtractCommand(receiver, model.getFirst(), model.getSecond());
            executeCommand(command);
        } catch (ArithmeticException e) {
            updateView("Ошибка: " + e.getMessage());
        } catch (NumberFormatException e) {
            updateView("Ошибка: " + e.getMessage());
        }
    }

    private void multiply() {
        try {
            prepare();
            ArithmeticCommand command = new MultiplyCommand(receiver, model.getFirst(), model.getSecond());
            executeCommand(command);
        } catch (ArithmeticException e) {
            updateView("Ошибка: " + e.getMessage());
        } catch (NumberFormatException e) {
            updateView("Ошибка: " + e.getMessage());
        }
    }

    private void divide() {
        try {
            prepare();
            ArithmeticCommand command = new DivideCommand(receiver, model.getFirst(), model.getSecond());
            executeCommand(command);
        } catch (ArithmeticException e) {
            updateView("Ошибка: " + e.getMessage());
        } catch (NumberFormatException e) {
            updateView("Ошибка: " + e.getMessage());
        }
    }

    private void prepare() {
        BigDecimal left = parse(view.getFirstText());
        BigDecimal right = parse(view.getSecondText());
        model.setOperands(left, right);
    }

    private void executeCommand(ArithmeticCommand command) {
        BigDecimal result = invoker.execute(command);
        lastCommand = command;
        model.setResult(result);
        updateView(command.getSymbol() + ": " + format(model.getFirst()) + " " + command.getSymbol()
                + " " + format(model.getSecond()) + " = " + format(result));
    }

    private void repeat() {
        if (lastCommand == null) {
            updateView("Сначала выберите действие: + - * /");
            return;
        }
        try {
            prepare();
            ArithmeticCommand command;
            if (lastCommand instanceof AddCommand) {
                command = new AddCommand(receiver, model.getFirst(), model.getSecond());
            } else if (lastCommand instanceof SubtractCommand) {
                command = new SubtractCommand(receiver, model.getFirst(), model.getSecond());
            } else if (lastCommand instanceof MultiplyCommand) {
                command = new MultiplyCommand(receiver, model.getFirst(), model.getSecond());
            } else {
                command = new DivideCommand(receiver, model.getFirst(), model.getSecond());
            }
            executeCommand(command);
        } catch (ArithmeticException e) {
            updateView("Ошибка: " + e.getMessage());
        } catch (NumberFormatException e) {
            updateView("Ошибка: " + e.getMessage());
        }
    }

    private void undo() {
        ArithmeticCommand command = invoker.undo();
        if (command == null) {
            updateView("Отменять нечего");
            return;
        }
        model.setResult(null);
        updateView("Отменено: " + command.getSymbol());
    }

    private void reset() {
        model.reset();
        invoker.clear();
        lastCommand = null;
        updateView("Сброшено");
    }

    private void swap() {
        model.swap();
        updateView("Операнды поменяны местами");
    }

    private void toFirst() {
        if (model.getResult() != null) {
            model.setOperands(model.getResult(), model.getSecond());
            updateView("Результат перенесён в первое поле");
        }
    }

    private void toSecond() {
        if (model.getResult() != null) {
            model.setOperands(model.getFirst(), model.getResult());
            updateView("Результат перенесён во второе поле");
        }
    }

    private void updateView(String status) {
        BigDecimal result = model.getResult();
        view.show(
                format(model.getFirst()),
                format(model.getSecond()),
                result == null ? "" : format(result),
                status);
        view.showHistory(buildHistoryLines());
    }

    private List<String> buildHistoryLines() {
        List<ArithmeticCommand> history = invoker.getHistory();
        List<String> lines = new java.util.ArrayList<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            lines.add(history.get(i).getSymbol());
        }
        return lines;
    }

    private BigDecimal parse(String text) {
        String cleaned = text.trim().replace(" ", "").replace(',', '.');
        if (cleaned.isEmpty()) {
            throw new NumberFormatException("пустое поле");
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("«" + text + "» — не число");
        }
    }

    private String format(BigDecimal value) {
        if (value == null || value.signum() == 0) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }
}
