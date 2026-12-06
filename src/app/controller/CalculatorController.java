package app.controller;

import app.command.AbstractArithmeticCommand;
import app.command.ArithmeticCommand;
import app.command.ArithmeticCommandFactory;
import app.command.ArithmeticCommandFactoryRegistry;
import app.command.ArithmeticCommandInvoker;
import app.command.ArithmeticReceiver;
import app.model.CalculatorEngine;

import java.math.BigDecimal;
import java.util.List;

public class CalculatorController {

    public interface Display {

        CalculatorViewModel readInputs();

        void showState(CalculatorViewModel viewModel, String status);

        void showHistory(List<String> lines);
    }

    private final CalculatorEngine model;
    private final ArithmeticReceiver receiver;
    private final ArithmeticCommandInvoker invoker;
    private final ArithmeticCommandFactoryRegistry factories;

    private Display display;
    private ArithmeticCommandFactory lastFactory;

    public CalculatorController(CalculatorEngine model,
                                ArithmeticReceiver receiver,
                                ArithmeticCommandInvoker invoker,
                                ArithmeticCommandFactoryRegistry factories) {
        this.model = model;
        this.receiver = receiver;
        this.invoker = invoker;
        this.factories = factories;
    }

    public void connectView(Display display) {
        this.display = display;
        updateView("Готов к работе");
    }

    public void onButtonClicked(String action) {
        if (action == null) {
            return;
        }
        if (action.equals("=")) {
            if (lastFactory == null) {
                updateView("Сначала выберите действие: + - * /");
            } else {
                calculate(lastFactory.getSymbol());
            }
        } else if (action.equals("undo")) {
            undoLastAction();
        } else if (action.equals("reset")) {
            resetAll();
        } else if (action.equals("swap")) {
            swapOperands();
        } else if (action.equals("toFirst")) {
            moveResultToFirst();
        } else if (action.equals("toSecond")) {
            moveResultToSecond();
        } else {
            calculate(action);
        }
    }

    public void calculate(String symbol) {
        ArithmeticCommandFactory factory = factories.find(symbol);
        if (factory == null) {
            updateView("Неизвестная операция: " + symbol);
            return;
        }
        try {
            CalculatorViewModel input = display.readInputs();
            BigDecimal left = NumberParser.parse(input.getFirstOperand());
            BigDecimal right = NumberParser.parse(input.getSecondOperand());

            model.updateOperands(left, right);

            ArithmeticCommand command = factory.create(receiver, left, right);
            BigDecimal result = invoker.runCommand(command);
            lastFactory = factory;
            model.showResult(result);

            updateView(factory.getTitle() + ": " + describeCommand(command) + " = " + NumberParser.format(result));
        } catch (InvalidInputException e) {
            updateView("Ошибка ввода: " + e.getMessage());
        } catch (ArithmeticException e) {
            updateView("Ошибка вычисления: " + e.getMessage());
        }
    }

    public void undoLastAction() {
        ArithmeticCommand command = invoker.undoLastCommand();
        if (command == null) {
            updateView("Отменять нечего");
            return;
        }
        model.showResult(null);
        updateView("Отменено: " + describeCommand(command));
    }

    public void resetAll() {
        model.reset();
        invoker.clearHistory();
        lastFactory = null;
        updateView("Сброшено");
    }

    public void swapOperands() {
        model.swapOperands();
        updateView("Операнды поменяны местами");
    }

    public void moveResultToFirst() {
        model.resultToFirstOperand();
        updateView("Результат перенесён в первое поле");
    }

    public void moveResultToSecond() {
        model.resultToSecondOperand();
        updateView("Результат перенесён во второе поле");
    }

    public List<ArithmeticCommandFactory> getOperationFactories() {
        return factories.getAll();
    }

    public List<String> getHistoryLines() {
        List<ArithmeticCommand> history = invoker.getHistory();
        List<String> lines = new java.util.ArrayList<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            lines.add(describeCommand(history.get(i)));
        }
        return lines;
    }

    private void updateView(String status) {
        if (display == null) {
            return;
        }
        BigDecimal result = model.getResult();
        CalculatorViewModel viewModel = new CalculatorViewModel(
                NumberParser.format(model.getFirstOperand()),
                NumberParser.format(model.getSecondOperand()),
                result == null ? "" : NumberParser.format(result));

        display.showState(viewModel, status);
        display.showHistory(getHistoryLines());
    }

    private String describeCommand(ArithmeticCommand command) {
        if (command instanceof AbstractArithmeticCommand) {
            return ((AbstractArithmeticCommand) command).getDescription();
        }
        return command.getName();
    }
}
