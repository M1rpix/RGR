package app;

import app.command.AbstractArithmeticCommand;
import app.command.AddCommand;
import app.command.ArithmeticCommand;
import app.command.ArithmeticCommandFactory;
import app.command.ArithmeticCommandFactoryRegistry;
import app.command.ArithmeticCommandInvoker;
import app.command.ArithmeticReceiver;
import app.controller.CalculatorController;
import app.controller.CalculatorViewModel;
import app.controller.NumberParser;
import app.model.CalculatorEngine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Test {

    private static int ok = 0;
    private static int errors = 0;

    public static void main(String[] args) {
        testOperations();
        testCommands();
        testFactories();
        testInvoker();
        testController();
        testParser();

        System.out.println();
        System.out.println("Успешно: " + ok + ", с ошибкой: " + errors);
        if (errors > 0) {
            System.exit(1);
        }
    }

    private static void testOperations() {
        System.out.println("--- Арифметика ---");
        ArithmeticReceiver receiver = new ArithmeticReceiver();

        check("0.1 + 0.2 = 0.3",
                calc(receiver, ArithmeticReceiver.Operation.ADD, "0.1", "0.2").compareTo(new BigDecimal("0.3")) == 0);
        check("7 - 10 = -3",
                calc(receiver, ArithmeticReceiver.Operation.SUBTRACT, "7", "10").compareTo(new BigDecimal("-3")) == 0);
        check("12 * 1.5 = 18",
                calc(receiver, ArithmeticReceiver.Operation.MULTIPLY, "12", "1.5").compareTo(new BigDecimal("18")) == 0);
        check("9 / 4 = 2.25",
                calc(receiver, ArithmeticReceiver.Operation.DIVIDE, "9", "4").compareTo(new BigDecimal("2.25")) == 0);

        boolean exception = false;
        try {
            calc(receiver, ArithmeticReceiver.Operation.DIVIDE, "5", "0");
        } catch (ArithmeticException e) {
            exception = true;
        }
        check("деление на ноль даёт исключение", exception);
    }

    private static void testCommands() {
        System.out.println("--- Команда ---");
        ArithmeticReceiver receiver = new ArithmeticReceiver();
        ArithmeticCommand command = new AddCommand(receiver, new BigDecimal("12"), new BigDecimal("5"));

        check("операнды сохранены в команде",
                ((AddCommand) command).getLeft().compareTo(new BigDecimal("12")) == 0);
        check("до выполнения результата нет", ((AddCommand) command).getResult() == null);
        check("execute вернул 17", command.execute().compareTo(new BigDecimal("17")) == 0);
        check("описание команды \"12 + 5\"", "12 + 5".equals(((AddCommand) command).getDescription()));

        command.undo();
        check("после undo результат сброшен", ((AddCommand) command).getResult() == null);
        check("получатель больше не занят", !receiver.hasUndoableAction());
    }

    private static void testFactories() {
        System.out.println("--- Фабричный метод ---");
        ArithmeticReceiver receiver = new ArithmeticReceiver();
        ArithmeticCommandFactoryRegistry registry = ArithmeticCommandFactoryRegistry.createDefault();

        check("четыре операции зарегистрированы", registry.getAll().size() == 4);

        ArithmeticCommandFactory addFactory = registry.find("+");
        check("фабрика + создаёт AddCommand",
                addFactory.create(receiver, BigDecimal.ONE, BigDecimal.ONE) instanceof AddCommand);

        check("неизвестная операция не найдена", registry.find("x") == null);
    }

    private static void testInvoker() {
        System.out.println("--- Инициатор ---");
        ArithmeticReceiver receiver = new ArithmeticReceiver();
        ArithmeticCommandInvoker invoker = new ArithmeticCommandInvoker();
        ArithmeticCommandFactoryRegistry registry = ArithmeticCommandFactoryRegistry.createDefault();

        invoker.runCommand(registry.find("+").create(receiver, new BigDecimal("1"), new BigDecimal("2")));
        invoker.runCommand(registry.find("*").create(receiver, new BigDecimal("3"), new BigDecimal("4")));

        check("в истории две команды", invoker.getHistorySize() == 2);

        invoker.undoLastCommand();
        check("после отмены осталась одна", invoker.getHistorySize() == 1);
        check("получатель свободен", !receiver.hasUndoableAction());

        invoker.undoLastCommand();
        check("отменить больше нечего", invoker.undoLastCommand() == null);

        invoker.clearHistory();
        check("история очищена", invoker.getHistorySize() == 0);
    }

    private static void testController() {
        System.out.println("--- Контроллер ---");
        CalculatorEngine model = new CalculatorEngine();
        ArithmeticReceiver receiver = new ArithmeticReceiver();
        ArithmeticCommandInvoker invoker = new ArithmeticCommandInvoker();
        CalculatorController controller = new CalculatorController(
                model, receiver, invoker, ArithmeticCommandFactoryRegistry.createDefault());

        FakeDisplay display = new FakeDisplay();
        display.first = "12";
        display.second = "5";
        controller.connectView(display);

        controller.onButtonClicked("+");
        check("12 + 5 = 17", "17".equals(display.lastResult));
        check("в журнале строка 12 + 5", !display.history.isEmpty() && "12 + 5".equals(display.history.get(0)));

        display.first = "5";
        display.second = "0";
        controller.onButtonClicked("/");
        check("деление на ноль показывает ошибку",
                display.lastStatus != null && display.lastStatus.contains("Деление на ноль"));

        display.first = "abc";
        display.second = "1";
        controller.onButtonClicked("*");
        check("неверный ввод показывает ошибку",
                display.lastStatus != null && display.lastStatus.contains("не число"));

        controller.onButtonClicked("undo");
        check("отмена работает через контроллер", invoker.getHistorySize() == 0);

        controller.onButtonClicked("reset");
        check("после сброса операнды нули",
                model.getFirstOperand().signum() == 0 && model.getResult() == null);
    }

    private static void testParser() {
        System.out.println("--- Разбор чисел ---");
        check("запятая как разделитель", NumberParser.parse("1,5").compareTo(new BigDecimal("1.5")) == 0);
        check("пробелы в числе", NumberParser.parse("1 000,25").compareTo(new BigDecimal("1000.25")) == 0);
        check("формат 300.00 -> 300", "300".equals(NumberParser.format(new BigDecimal("300.00"))));

        boolean exception = false;
        try {
            NumberParser.parse("abc");
        } catch (RuntimeException e) {
            exception = true;
        }
        check("текст не принимается", exception);
    }

    private static BigDecimal calc(ArithmeticReceiver receiver,
                                   ArithmeticReceiver.Operation operation,
                                   String left,
                                   String right) {
        return receiver.execute(operation, new BigDecimal(left), new BigDecimal(right));
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            ok++;
            System.out.println("  OK   " + name);
        } else {
            errors++;
            System.out.println("  FAIL " + name);
        }
    }

    private static class FakeDisplay implements CalculatorController.Display {

        String first = "0";
        String second = "0";
        String lastResult = "";
        String lastStatus;
        List<String> history = new ArrayList<>();

        @Override
        public CalculatorViewModel readInputs() {
            return new CalculatorViewModel(first, second, lastResult);
        }

        @Override
        public void showState(CalculatorViewModel viewModel, String status) {
            lastResult = viewModel.getResult();
            lastStatus = status;
        }

        @Override
        public void showHistory(List<String> lines) {
            history = lines;
        }
    }
}
