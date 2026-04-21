import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class BankApp extends JFrame {
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private User currentUser;

    public BankApp() {
        setTitle("Le Bail Bank");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(245, 247, 240));

        cardPanel.add(new LoginPanel(this), "login");
        cardPanel.add(new RegisterPanel(this), "register");
        cardPanel.add(new DashboardPanel(this), "dashboard");

        add(cardPanel);
        setVisible(true);
    }

    public void showLoginScreen() {
        cardLayout.show(cardPanel, "login");
        currentUser = null;
    }

    public void showRegisterScreen() {
        cardLayout.show(cardPanel, "register");
    }

    public void showDashboardScreen(User user) {
        currentUser = user;
        cardLayout.show(cardPanel, "dashboard");
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new BankApp();
            }
        });
    }
}

class LoginPanel extends JPanel {
    private JTextField accountNumberField;
    private JPasswordField pinField;
    private JLabel errorLabel;
    private BankApp parent;

    public LoginPanel(BankApp parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel logoLabel = new JLabel("🏦");
        logoLabel.setFont(new Font("Arial", Font.PLAIN, 48));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(logoLabel, gbc);

        JLabel titleLabel = new JLabel("Le Bail Bank");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(45, 80, 22));
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 20, 10);
        add(titleLabel, gbc);

        JLabel accountLabel = new JLabel("Account Number:");
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        accountLabel.setForeground(new Color(26, 26, 46));
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 40, 5, 40);
        add(accountLabel, gbc);

        accountNumberField = new JTextField(20);
        accountNumberField.setBackground(new Color(240, 242, 236));
        accountNumberField.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 3;
        gbc.insets = new Insets(5, 40, 10, 40);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(accountNumberField, gbc);

        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        pinLabel.setForeground(new Color(26, 26, 46));
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(10, 40, 5, 40);
        add(pinLabel, gbc);

        pinField = new JPasswordField(20);
        pinField.setBackground(new Color(240, 242, 236));
        pinField.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 5;
        gbc.insets = new Insets(5, 40, 20, 40);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(pinField, gbc);

        errorLabel = new JLabel("");
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        errorLabel.setForeground(new Color(255, 82, 82));
        gbc.gridy = 6;
        gbc.insets = new Insets(5, 40, 10, 40);
        gbc.fill = GridBagConstraints.NONE;
        add(errorLabel, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(181, 229, 80));
        loginButton.setForeground(new Color(26, 26, 46));
        loginButton.setFont(new Font("Arial", Font.PLAIN, 14));
        loginButton.setPreferredSize(new Dimension(200, 45));
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 40, 10, 40);
        gbc.fill = GridBagConstraints.NONE;
        add(loginButton, gbc);

        JButton registerButton = new JButton("Create Account");
        registerButton.setBackground(new Color(45, 80, 22));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.PLAIN, 14));
        registerButton.setPreferredSize(new Dimension(200, 45));
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                parent.showRegisterScreen();
            }
        });
        gbc.gridy = 8;
        gbc.insets = new Insets(5, 40, 10, 40);
        add(registerButton, gbc);
    }

    private void handleLogin() {
        String accountNumber = accountNumberField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        errorLabel.setText("");

        if (accountNumber.isEmpty() || pin.isEmpty()) {
            errorLabel.setText("Account number and PIN are required.");
            return;
        }

        try {
            User user = UserStorage.getUser(accountNumber);
            if (user == null) {
                errorLabel.setText("Account not found.");
                return;
            }

            if (!user.pin.equals(pin)) {
                errorLabel.setText("Invalid PIN.");
                return;
            }

            accountNumberField.setText("");
            pinField.setText("");
            parent.showDashboardScreen(user);
        } catch (IOException ex) {
            errorLabel.setText("Error reading account data.");
            ex.printStackTrace();
        }
    }
}

class RegisterPanel extends JPanel {
    private JTextField nameField;
    private JTextField addressField;
    private JTextField accountNumberField;
    private JPasswordField pinField;
    private JTextField depositField;
    private JLabel errorLabel;
    private BankApp parent;

    public RegisterPanel(BankApp parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(45, 80, 22));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 20, 10);
        add(titleLabel, gbc);

        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridwidth = 1;

        addField("Full Name:", nameField = new JTextField(25), gbc, 1);
        addField("Address:", addressField = new JTextField(25), gbc, 3);
        addField("Account Number:", accountNumberField = new JTextField(25), gbc, 5);

        JButton generateButton = new JButton("Generate");
        generateButton.setBackground(new Color(181, 229, 80));
        generateButton.setFont(new Font("Arial", Font.PLAIN, 12));
        generateButton.setPreferredSize(new Dimension(100, 30));
        generateButton.setBorderPainted(false);
        generateButton.setFocusPainted(false);
        generateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateAccountNumber();
            }
        });
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.insets = new Insets(8, 5, 8, 10);
        add(generateButton, gbc);

        addField("PIN (4-6 digits):", pinField = new JPasswordField(25), gbc, 7);
        addField("Initial Deposit (RM):", depositField = new JTextField(25), gbc, 9);

        errorLabel = new JLabel("");
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        errorLabel.setForeground(new Color(255, 82, 82));
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 40, 10, 40);
        add(errorLabel, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));

        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(181, 229, 80));
        registerButton.setForeground(new Color(26, 26, 46));
        registerButton.setFont(new Font("Arial", Font.PLAIN, 14));
        registerButton.setPreferredSize(new Dimension(120, 40));
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });
        buttonPanel.add(registerButton);

        JButton backButton = new JButton("Back");
        backButton.setBackground(new Color(45, 80, 22));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.PLAIN, 14));
        backButton.setPreferredSize(new Dimension(120, 40));
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                parent.showLoginScreen();
            }
        });
        buttonPanel.add(backButton);

        gbc.gridy = 11;
        gbc.insets = new Insets(20, 10, 20, 10);
        add(buttonPanel, gbc);
    }

    private void addField(String labelText, JTextField field, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(new Color(26, 26, 46));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 40, 2, 10);
        gbc.fill = GridBagConstraints.NONE;
        add(label, gbc);

        field.setBackground(new Color(240, 242, 236));
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 0;
        gbc.gridy = row + 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(2, 40, 8, 40);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(field, gbc);
    }

    private void generateAccountNumber() {
        try {
            String accountNumber = UserStorage.generateAccountNumber();
            accountNumberField.setText(accountNumber);
            errorLabel.setText("");
        } catch (IOException ex) {
            errorLabel.setText("Error generating account number.");
        }
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String accountNumber = accountNumberField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        String depositStr = depositField.getText().trim();

        errorLabel.setText("");

        if (name.isEmpty() || address.isEmpty() || accountNumber.isEmpty() || pin.isEmpty() || depositStr.isEmpty()) {
            errorLabel.setText("All fields are required.");
            return;
        }

        if (pin.length() < 4 || pin.length() > 6 || !pin.matches("\\d+")) {
            errorLabel.setText("PIN must be 4-6 numeric digits.");
            return;
        }

        if (!accountNumber.startsWith("ACC")) {
            errorLabel.setText("Account number must start with ACC.");
            return;
        }

        double deposit;
        try {
            deposit = Double.parseDouble(depositStr);
            if (deposit < 0) {
                errorLabel.setText("Deposit must be a positive amount.");
                return;
            }
        } catch (NumberFormatException ex) {
            errorLabel.setText("Invalid deposit amount.");
            return;
        }

        try {
            if (UserStorage.userExists(accountNumber)) {
                errorLabel.setText("Account number already exists.");
                return;
            }

            User newUser = new User(name, address, accountNumber, pin, deposit);
            UserStorage.saveUser(newUser);

            nameField.setText("");
            addressField.setText("");
            accountNumberField.setText("");
            pinField.setText("");
            depositField.setText("");

            JOptionPane.showMessageDialog(this, "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            parent.showLoginScreen();
        } catch (IOException ex) {
            errorLabel.setText("Error creating account.");
        }
    }
}

class DashboardPanel extends JPanel {
    private BankApp parent;
    private User currentUser;
    private JLabel balanceLabel;
    private JLabel nameLabel;
    private JLabel accountLabel;
    private JPanel transactionPanel;

    public DashboardPanel(BankApp parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 240));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 240));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(255, 82, 82));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.PLAIN, 12));
        logoutButton.setPreferredSize(new Dimension(100, 35));
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                parent.showLoginScreen();
            }
        });

        JPanel logoutPanel = new JPanel();
        logoutPanel.setOpaque(false);
        logoutPanel.add(logoutButton);
        topPanel.add(logoutPanel, BorderLayout.EAST);

        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(new Color(45, 80, 22));
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel greetingLabel = new JLabel("Welcome to Le Bail Bank");
        greetingLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        greetingLabel.setForeground(Color.WHITE);
        cardPanel.add(greetingLabel);

        JPanel userPanel = new JPanel();
        userPanel.setOpaque(false);
        userPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));

        JLabel avatarLabel = new JLabel("👤");
        avatarLabel.setFont(new Font("Arial", Font.PLAIN, 36));
        userPanel.add(avatarLabel);

        nameLabel = new JLabel("");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);
        userPanel.add(nameLabel);

        cardPanel.add(userPanel);

        JLabel balanceTitleLabel = new JLabel("Available Balance");
        balanceTitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        balanceTitleLabel.setForeground(new Color(200, 255, 200));
        cardPanel.add(balanceTitleLabel);

        balanceLabel = new JLabel("RM 0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 32));
        balanceLabel.setForeground(new Color(181, 229, 80));
        cardPanel.add(balanceLabel);

        accountLabel = new JLabel("Account: ••••••");
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        accountLabel.setForeground(new Color(200, 255, 200));
        cardPanel.add(accountLabel);

        topPanel.add(cardPanel, BorderLayout.CENTER);
        return topPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(245, 247, 240));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top section: action buttons + history title (fixed height)
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel actionPanel = new JPanel();
        actionPanel.setOpaque(false);
        actionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton depositButton = new JButton("⬇ Deposit");
        depositButton.setBackground(new Color(181, 229, 80));
        depositButton.setForeground(new Color(26, 26, 46));
        depositButton.setFont(new Font("Arial", Font.PLAIN, 12));
        depositButton.setPreferredSize(new Dimension(130, 45));
        depositButton.setBorderPainted(false);
        depositButton.setFocusPainted(false);
        depositButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showDepositDialog();
            }
        });
        actionPanel.add(depositButton);

        JButton withdrawButton = new JButton("⬆ Withdraw");
        withdrawButton.setBackground(new Color(181, 229, 80));
        withdrawButton.setForeground(new Color(26, 26, 46));
        withdrawButton.setFont(new Font("Arial", Font.PLAIN, 12));
        withdrawButton.setPreferredSize(new Dimension(130, 45));
        withdrawButton.setBorderPainted(false);
        withdrawButton.setFocusPainted(false);
        withdrawButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showWithdrawDialog();
            }
        });
        actionPanel.add(withdrawButton);

        JButton infoButton = new JButton("ℹ Info");
        infoButton.setBackground(new Color(45, 80, 22));
        infoButton.setForeground(Color.WHITE);
        infoButton.setFont(new Font("Arial", Font.PLAIN, 12));
        infoButton.setPreferredSize(new Dimension(130, 45));
        infoButton.setBorderPainted(false);
        infoButton.setFocusPainted(false);
        infoButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showAccountInfo();
            }
        });
        actionPanel.add(infoButton);

        topSection.add(actionPanel);

        JLabel historyLabel = new JLabel("Transaction History");
        historyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        historyLabel.setForeground(new Color(26, 26, 46));
        historyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topSection.add(historyLabel);
        topSection.add(Box.createVerticalStrut(8));

        centerPanel.add(topSection, BorderLayout.NORTH);

        // Scroll pane fills all remaining space via CENTER
        transactionPanel = new JPanel();
        transactionPanel.setLayout(new BoxLayout(transactionPanel, BoxLayout.Y_AXIS));
        transactionPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(transactionPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        return centerPanel;
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            refreshDashboard();
        }
    }

    private void refreshDashboard() {
        currentUser = parent.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        try {
            currentUser = UserStorage.getUser(currentUser.accountNumber);
            parent.setCurrentUser(currentUser);

            String initials = currentUser.name.substring(0, 1).toUpperCase();
            nameLabel.setText(initials);

            balanceLabel.setText(String.format("RM %.2f", currentUser.balance));
            String maskedAccount = "••••" + currentUser.accountNumber.substring(Math.max(0, currentUser.accountNumber.length() - 4));
            accountLabel.setText("Account: " + maskedAccount);

            transactionPanel.removeAll();
            Transaction[] transactions = TransactionStorage.getLastTransactions(currentUser.accountNumber, 10);

            if (transactions.length == 0) {
                JLabel emptyLabel = new JLabel("No transactions yet");
                emptyLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                emptyLabel.setForeground(new Color(138, 138, 154));
                transactionPanel.add(emptyLabel);
            } else {
                for (int i = 0; i < transactions.length; i++) {
                    transactionPanel.add(createTransactionRow(transactions[i]));
                    transactionPanel.add(Box.createVerticalStrut(8));
                }
            }

            transactionPanel.revalidate();
            transactionPanel.repaint();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private JPanel createTransactionRow(Transaction trans) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        String icon = trans.type.equalsIgnoreCase("Deposit") ? "⬇" : "⬆";
        Color typeColor = trans.type.equalsIgnoreCase("Deposit") ? new Color(181, 229, 80) : new Color(255, 82, 82);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        iconLabel.setForeground(typeColor);
        row.add(iconLabel, BorderLayout.WEST);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        JLabel typeLabel = new JLabel(trans.type);
        typeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        typeLabel.setForeground(new Color(26, 26, 46));
        centerPanel.add(typeLabel, BorderLayout.NORTH);

        JLabel timeLabel = new JLabel(trans.timestamp);
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        timeLabel.setForeground(new Color(138, 138, 154));
        centerPanel.add(timeLabel, BorderLayout.SOUTH);

        row.add(centerPanel, BorderLayout.CENTER);

        JLabel amountLabel = new JLabel(String.format("RM %.2f", trans.amount));
        amountLabel.setFont(new Font("Arial", Font.BOLD, 13));
        amountLabel.setForeground(typeColor);
        row.add(amountLabel, BorderLayout.EAST);

        return row;
    }

    private void showDepositDialog() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JLabel amountLabel = new JLabel("Amount (RM):");
        JTextField amountField = new JTextField(15);
        amountField.setBackground(new Color(240, 242, 236));
        panel.add(amountLabel);
        panel.add(amountField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Deposit", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                currentUser.balance += amount;
                UserStorage.saveUser(currentUser);
                TransactionStorage.logTransaction(new Transaction(currentUser.accountNumber, "Deposit", amount, currentUser.balance));

                JOptionPane.showMessageDialog(this, "Deposit successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error processing deposit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showWithdrawDialog() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JLabel amountLabel = new JLabel("Amount (RM):");
        JTextField amountField = new JTextField(15);
        amountField.setBackground(new Color(240, 242, 236));
        panel.add(amountLabel);
        panel.add(amountField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Withdraw", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (currentUser.balance < amount) {
                    JOptionPane.showMessageDialog(this, "Insufficient balance.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                currentUser.balance -= amount;
                UserStorage.saveUser(currentUser);
                TransactionStorage.logTransaction(new Transaction(currentUser.accountNumber, "Withdrawal", amount, currentUser.balance));

                JOptionPane.showMessageDialog(this, "Withdrawal successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshDashboard();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error processing withdrawal.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAccountInfo() {
        if (currentUser == null) {
            return;
        }

        String info = String.format(
            "Full Name: %s\nAddress: %s\nAccount Number: %s\nBalance: RM %.2f",
            currentUser.name,
            currentUser.address,
            currentUser.accountNumber,
            currentUser.balance
        );

        JOptionPane.showMessageDialog(this, info, "Account Information", JOptionPane.INFORMATION_MESSAGE);
    }
}