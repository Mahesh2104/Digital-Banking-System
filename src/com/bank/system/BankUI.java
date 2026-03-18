package com.bank.system;

import javax.swing.*;
import java.awt.*;

public class BankUI extends JFrame {

    private JTextField fromField, toField, amountField;
    private JTextField payAccField, payAmountField;
    private JTextArea outputArea;

    public BankUI() {

        setTitle("💳 Digital Banking System");
        setSize(600, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🌈 Background
        getContentPane().setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(15, 15));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 14);

        // =========================
        // 🔷 MAIN PANEL
        // =========================
        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));

        // =========================
        // 💸 TRANSFER PANEL
        // =========================
        JPanel transferPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        transferPanel.setBorder(BorderFactory.createTitledBorder("💸 Fund Transfer"));
        transferPanel.setBackground(Color.WHITE);

        fromField = new JTextField();
        toField = new JTextField();
        amountField = new JTextField();

        styleField(fromField, fieldFont);
        styleField(toField, fieldFont);
        styleField(amountField, fieldFont);

        JButton transferBtn = new JButton("Transfer Money");
        styleButton(transferBtn, btnFont, new Color(52, 152, 219));

        transferPanel.add(createLabel("From Account:", labelFont));
        transferPanel.add(fromField);
        transferPanel.add(createLabel("To Account:", labelFont));
        transferPanel.add(toField);
        transferPanel.add(createLabel("Amount:", labelFont));
        transferPanel.add(amountField);
        transferPanel.add(new JLabel());
        transferPanel.add(transferBtn);

        // =========================
        // 🏪 PAYMENT PANEL
        // =========================
        JPanel paymentPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        paymentPanel.setBorder(BorderFactory.createTitledBorder("🏪 Merchant Payment"));
        paymentPanel.setBackground(Color.WHITE);

        payAccField = new JTextField();
        payAmountField = new JTextField();

        styleField(payAccField, fieldFont);
        styleField(payAmountField, fieldFont);

        JButton payBtn = new JButton("Pay Merchant");
        styleButton(payBtn, btnFont, new Color(46, 204, 113));

        paymentPanel.add(createLabel("Account ID:", labelFont));
        paymentPanel.add(payAccField);
        paymentPanel.add(createLabel("Amount:", labelFont));
        paymentPanel.add(payAmountField);
        paymentPanel.add(new JLabel());
        paymentPanel.add(payBtn);

        mainPanel.add(transferPanel);
        mainPanel.add(paymentPanel);

        // =========================
        // 📜 OUTPUT AREA
        // =========================
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        outputArea.setBackground(new Color(30, 30, 30));
        outputArea.setForeground(Color.GREEN);

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📜 Transaction Logs"));

        add(mainPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // =========================
        // ⚡ BUTTON ACTIONS (UNCHANGED LOGIC)
        // =========================

        transferBtn.addActionListener(e -> {
            new Thread(() -> {
                try {
                    int from = Integer.parseInt(fromField.getText());
                    int to = Integer.parseInt(toField.getText());
                    double amt = Double.parseDouble(amountField.getText());

                    transferBtn.setEnabled(false);

                    String result = BankService.transferMoney(from, to, amt);

                    SwingUtilities.invokeLater(() -> {
                        outputArea.append(result + "\n\n");
                        transferBtn.setEnabled(true);
                    });

                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        outputArea.append("❌ Invalid Input\n\n");
                        transferBtn.setEnabled(true);
                    });
                }
            }).start();
        });

        payBtn.addActionListener(e -> {
            new Thread(() -> {
                try {
                    int acc = Integer.parseInt(payAccField.getText());
                    double amt = Double.parseDouble(payAmountField.getText());

                    payBtn.setEnabled(false);

                    String result = PaymentService.makePayment(acc, amt);

                    SwingUtilities.invokeLater(() -> {
                        outputArea.append(result + "\n\n");
                        payBtn.setEnabled(true);
                    });

                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        outputArea.append("❌ Invalid Input\n\n");
                        payBtn.setEnabled(true);
                    });
                }
            }).start();
        });
    }

    // =========================
    // 🎨 UI HELPERS
    // =========================

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private void styleField(JTextField field, Font font) {
        field.setFont(font);
        field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
    }

    private void styleButton(JButton button, Font font, Color color) {
        button.setFont(font);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // =========================
    // 🚀 MAIN METHOD
    // =========================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BankUI().setVisible(true);
        });
    }
}