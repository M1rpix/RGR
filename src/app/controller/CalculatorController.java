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
    private String lastSymbol;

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
        if ("=".equals(action)) {
            if (lastSymbol == null) {
                updateView("Сначала выберите действие: + - * /");
            } else {
                calculate(lastSymbol);
            }
        } else if ("undo".equals(action)) {
            undo();
        } else if ("reset".equals(action)) {
            reset();
        } else if ("swap".equals(action)) {
            model.swap();
            updateView("Операнды поменяны местами");
        } else if ("toFirst".equals(action)) {
            if (model.getResult() != null) {
                model.setOperands(model.getResult(), model.getSecond());
                updateView("Результат перенесён в первое поле");
            }
        } else if ("toSecond".equals(action)) {
            if (model.getResult() != null) {
                model.setOperands(model.getFirst(), model.getResult());
                updateView("Результат перенесён во второе поле");
            }
        } else {
            calculate(action);
        }
    }

    private void calculate(String symbol) {
        try {
            BigDecimal left = parse(view.getFirstText());
            BigDecimal right = parse(view.getSecondText());
            model.setOperands(left, right);

            ArithmeticCommand command = createCommand(symbol, left, right);
            BigDecimal result = invoker.execute(command);
            lastSymbol = symbol;
            model.setResult(result);

            updateView(symbol + ": " + format(left) + " " + symbol + " " + format(right)
                    + " = " + format(result));
        } catch (ArithmeticException e) {
            updateView("Ошибка: " + e.getMessage());
        } catch (NumberFormatException e) {
            updateView("Ошибка: " + e.getMessage());
        }
    }

    private ArithmeticCommand createCommand(String symbol, BigDecimal left, BigDecimal right) {
        switch (symbol) {
            case "+":
                return new AddCommand(receiver, left, right);
            case "-":
                return new SubtractCommand(receiver, left, right);
            case "*":
                return new MultiplyCommand(receiver, left, right);
            case "/":
                return new DivideCommand(receiver, left, right);
            default:
                throw new IllegalArgumentException("Неизвестная операция: " + symbol);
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
        lastSymbol = null;
        updateView("Сброшено");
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
