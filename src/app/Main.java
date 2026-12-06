package app;

import app.command.ArithmeticCommandFactoryRegistry;
import app.command.ArithmeticCommandInvoker;
import app.command.ArithmeticReceiver;
import app.controller.CalculatorController;
import app.model.CalculatorEngine;
import app.view.MainView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                }

                CalculatorEngine model = new CalculatorEngine();
                ArithmeticReceiver receiver = new ArithmeticReceiver();
                ArithmeticCommandInvoker invoker = new ArithmeticCommandInvoker();
                ArithmeticCommandFactoryRegistry factories = ArithmeticCommandFactoryRegistry.createDefault();

                CalculatorController controller = new CalculatorController(model, receiver, invoker, factories);

                MainView view = new MainView(controller.getOperationFactories());
                view.onAnyButton(controller::onButtonClicked);
                controller.connectView(view);

                view.setLocationRelativeTo(null);
                view.setVisible(true);
            }
        });
    }
}
