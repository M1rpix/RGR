package app;

import app.controller.CalculatorController;
import app.view.MainView;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculatorController controller = new CalculatorController();
            MainView view = new MainView();

            view.onAnyButton(controller::onButtonClicked);
            controller.connectView(view);
            view.setVisible(true);
        });
    }
}
