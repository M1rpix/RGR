package app;

import app.controller.CalculatorController;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorController.getInstance()::start);
    }
}
