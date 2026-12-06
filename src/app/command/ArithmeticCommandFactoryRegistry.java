package app.command;

import java.util.ArrayList;
import java.util.List;

public class ArithmeticCommandFactoryRegistry {

    private final List<ArithmeticCommandFactory> factories = new ArrayList<>();

    public static ArithmeticCommandFactoryRegistry createDefault() {
        ArithmeticCommandFactoryRegistry registry = new ArithmeticCommandFactoryRegistry();
        registry.register(new AddCommandFactory());
        registry.register(new SubtractCommandFactory());
        registry.register(new MultiplyCommandFactory());
        registry.register(new DivideCommandFactory());
        return registry;
    }

    public void register(ArithmeticCommandFactory factory) {
        for (ArithmeticCommandFactory existing : factories) {
            if (existing.getSymbol().equals(factory.getSymbol())) {
                throw new IllegalArgumentException("Операция уже есть: " + factory.getSymbol());
            }
        }
        factories.add(factory);
    }

    public ArithmeticCommandFactory find(String symbol) {
        if (symbol == null) {
            return null;
        }
        for (ArithmeticCommandFactory factory : factories) {
            if (factory.getSymbol().equals(symbol)) {
                return factory;
            }
        }
        return null;
    }

    public List<ArithmeticCommandFactory> getAll() {
        return List.copyOf(factories);
    }
}
