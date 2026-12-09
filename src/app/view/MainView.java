package app.view;

import app.controller.CalculatorController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public class MainView extends JFrame implements CalculatorController.Display {

    private final JTextField firstField = new JTextField("0");
    private final JTextField secondField = new JTextField("0");
    private final JTextArea resultArea = new JTextArea();
    private final JTextArea historyArea = new JTextArea();
    private final JLabel statusLabel = new JLabel(" ");

    private Consumer<String> buttonHandler;

    public MainView() {
        super("Калькулятор");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel fields = new JPanel(new GridLayout(1, 2, 12, 0));
        fields.add(labeled("Первое число", firstField));
        fields.add(labeled("Второе число", secondField));

        JPanel operations = new JPanel(new GridLayout(1, 4, 6, 0));
        for (String symbol : new String[]{"+", "-", "*", "/"}) {
            operations.add(button(symbol, symbol));
        }

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.add(fields, BorderLayout.CENTER);
        top.add(operations, BorderLayout.EAST);
        operations.setPreferredSize(new Dimension(220, 0));

        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));

        JButton equals = button("=", "=");
        equals.setPreferredSize(new Dimension(90, 0));

        JPanel result = new JPanel(new BorderLayout(10, 0));
        result.add(labeled("Результат", new JScrollPane(resultArea)), BorderLayout.CENTER);
        result.add(equals, BorderLayout.EAST);

        historyArea.setEditable(false);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 5));
        buttons.add(button("Результат -> 1-е поле", "toFirst"));
        buttons.add(button("Результат -> 2-е поле", "toSecond"));
        buttons.add(button("Поменять местами", "swap"));
        buttons.add(button("Отменить", "undo"));
        buttons.add(button("Сброс", "reset"));
        buttons.setPreferredSize(new Dimension(180, 0));

        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.add(labeled("Журнал команд", new JScrollPane(historyArea)), BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        content.add(top, BorderLayout.NORTH);
        content.add(result, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        content.add(statusLabel, BorderLayout.PAGE_END);

        setContentPane(content);
        setSize(700, 440);
        setMinimumSize(new Dimension(620, 400));
        setLocationRelativeTo(null);
    }

    public void onAnyButton(Consumer<String> handler) {
        this.buttonHandler = handler;
    }

    @Override
    public String getFirstText() {
        return firstField.getText();
    }

    @Override
    public String getSecondText() {
        return secondField.getText();
    }

    @Override
    public void show(String first, String second, String result, String status) {
        firstField.setText(first);
        secondField.setText(second);
        resultArea.setText(result);
        statusLabel.setText(status);
    }

    @Override
    public void showHistory(List<String> lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append('\n');
        }
        historyArea.setText(text.toString());
    }

    private JButton button(String text, String action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> buttonHandler.accept(action));
        return button;
    }

    private JPanel labeled(String caption, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        JLabel label = new JLabel(caption);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }
}
