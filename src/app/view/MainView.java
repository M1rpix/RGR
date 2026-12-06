package app.view;

import app.command.ArithmeticCommandFactory;
import app.controller.CalculatorController;
import app.controller.CalculatorViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public class MainView extends JFrame implements CalculatorController.Display {

    private final JTextField firstField = new JTextField(10);
    private final JTextField secondField = new JTextField(10);
    private final JTextArea resultArea = new JTextArea(1, 10);
    private final JLabel statusLabel = new JLabel(" ");
    private final JTextArea historyArea = new JTextArea(7, 0);

    private Consumer<String> actionHandler;

    public MainView(List<ArithmeticCommandFactory> operationFactories) {
        super("Калькулятор");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.add(buildOperandsPanel(operationFactories), BorderLayout.NORTH);
        body.add(buildResultPanel(), BorderLayout.CENTER);
        body.add(buildToolsPanel(), BorderLayout.SOUTH);

        content.add(buildTitle(), BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        content.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(content);

        setMinimumSize(new Dimension(700, 440));
        pack();
    }

    public void onAnyButton(Consumer<String> handler) {
        this.actionHandler = handler;
    }

    @Override
    public CalculatorViewModel readInputs() {
        return new CalculatorViewModel(firstField.getText(), secondField.getText(), resultArea.getText());
    }

    @Override
    public void showState(CalculatorViewModel viewModel, String status) {
        firstField.setText(viewModel.getFirstOperand());
        secondField.setText(viewModel.getSecondOperand());
        resultArea.setText(viewModel.getResult());
        if (status != null) {
            statusLabel.setText(status);
        }
    }

    @Override
    public void showHistory(List<String> lines) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            text.append(i + 1).append(". ").append(lines.get(i)).append("\n");
        }
        historyArea.setText(text.toString());
    }

    private JLabel buildTitle() {
        JLabel title = new JLabel("Калькулятор");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        return title;
    }

    private JPanel buildOperandsPanel(List<ArithmeticCommandFactory> operationFactories) {
        JPanel fields = new JPanel(new GridLayout(1, 2, 12, 0));
        fields.add(createFieldPanel("Первое число", firstField));
        fields.add(createFieldPanel("Второе число", secondField));

        JPanel operations = new JPanel(new GridLayout(1, operationFactories.size(), 6, 0));
        for (ArithmeticCommandFactory factory : operationFactories) {
            JButton button = new JButton(factory.getSymbol());
            button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));
            button.setToolTipText(factory.getTitle());
            button.addActionListener(e -> actionHandler.accept(factory.getSymbol()));
            operations.add(button);
        }

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.add(fields, BorderLayout.CENTER);
        panel.add(operations, BorderLayout.EAST);
        operations.setPreferredSize(new Dimension(220, 0));
        return panel;
    }

    private JPanel buildResultPanel() {
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        resultArea.setForeground(new Color(0x1D4ED8));
        resultArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setPreferredSize(new Dimension(10, 60));

        JButton equals = new JButton("=");
        equals.setFont(equals.getFont().deriveFont(Font.BOLD, 28f));
        equals.setPreferredSize(new Dimension(100, 0));
        equals.addActionListener(e -> actionHandler.accept("="));

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.add(createFieldPanel("Результат", scroll), BorderLayout.CENTER);
        panel.add(equals, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildToolsPanel() {
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Журнал команд"));
        scroll.setPreferredSize(new Dimension(10, 160));

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 5));
        buttons.add(createButton("Результат -> 1-е поле", "toFirst"));
        buttons.add(createButton("Результат -> 2-е поле", "toSecond"));
        buttons.add(createButton("Поменять местами", "swap"));
        buttons.add(createButton("Отменить", "undo"));
        buttons.add(createButton("Сброс", "reset"));
        buttons.setPreferredSize(new Dimension(180, 0));

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    private JLabel buildStatusBar() {
        statusLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 2));
        return statusLabel;
    }

    private JPanel createFieldPanel(String caption, java.awt.Component field) {
        JLabel label = new JLabel(caption);
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JButton createButton(String text, String action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> actionHandler.accept(action));
        return button;
    }
}
