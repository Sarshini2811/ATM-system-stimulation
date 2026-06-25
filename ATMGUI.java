// File: ATMGUI.java
// -----------------
// This class builds the ATM graphical user interface using Java Swing.
// It connects user actions (buttons, inputs) to AccountManager logic.

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ATMGUI extends JFrame {
    // Layout and data members
    private CardLayout cards = new CardLayout();  // Allows switching between screens
    private JPanel mainPanel = new JPanel(cards);
    private AccountManager manager = new AccountManager();  // Handles account logic
    private Account currentAccount;                         // Tracks currently logged-in account

    // Input fields for login/registration
    private JTextField loginPinField;
    private JTextField regNameField;
    private JPasswordField regPinField;
    private JTextField regDepositField;

    // Labels and areas for dashboard
    private JLabel lblWelcomeName;
    private JLabel lblBalance;
    private JTextArea miniStatementArea;

    // Constructor: setup window and screens
    public ATMGUI() {
        setTitle("Smart ATM - GUI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 420);
        setLocationRelativeTo(null); // Center window

        // Add panels (screens)
        mainPanel.add(createWelcomePanel(), "WELCOME");
        mainPanel.add(createDashboardPanel(), "DASHBOARD");
        add(mainPanel);

        // Show welcome screen initially
        cards.show(mainPanel, "WELCOME");
    }

    // ------------------- WELCOME SCREEN -------------------
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Welcome to Smart ATM", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        // Split screen into two sections: Login | Register
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.add(createLoginBox());
        center.add(createRegisterBox());
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // Login section
    private JPanel createLoginBox() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createTitledBorder("Login"));
        JPanel inner = new JPanel(new GridLayout(3, 1, 5, 5));

        inner.add(new JLabel("Enter 4-digit PIN:"));
        loginPinField = new JTextField();
        inner.add(loginPinField);

        JButton btnLogin = new JButton("Login");
        inner.add(btnLogin);
        p.add(inner, BorderLayout.CENTER);

        // Attach event handler for Login button
        btnLogin.addActionListener(e -> doLogin());
        return p;
    }

    // Login button logic
    private void doLogin() {
        try {
            int pin = Integer.parseInt(loginPinField.getText().trim());
            Account acc = manager.login(pin);
            if (acc == null) {
                JOptionPane.showMessageDialog(this, "Invalid PIN. Try again!");
                return;
            }

            // Login success → go to dashboard
            currentAccount = acc;
            lblWelcomeName.setText("Welcome, " + acc.getName());
            updateBalanceLabel();
            showMiniStatement();
            cards.show(mainPanel, "DASHBOARD");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 4-digit PIN.");
        }
    }

    // Registration section
    private JPanel createRegisterBox() {
        JPanel p = new JPanel(new GridLayout(7, 1, 4, 4));
        p.setBorder(BorderFactory.createTitledBorder("Register New Account"));

        // Input fields
        p.add(new JLabel("Name:"));
        regNameField = new JTextField(); p.add(regNameField);

        p.add(new JLabel("4-digit PIN:"));
        regPinField = new JPasswordField(); p.add(regPinField);

        p.add(new JLabel("Initial deposit (₹):"));
        regDepositField = new JTextField(); p.add(regDepositField);

        JButton btnReg = new JButton("Register"); p.add(btnReg);
        btnReg.addActionListener(e -> doRegister());
        return p;
    }

    // Registration button logic
    private void doRegister() {
        try {
            String name = regNameField.getText().trim();
            int pin = Integer.parseInt(new String(regPinField.getPassword()).trim());
            double deposit = Double.parseDouble(regDepositField.getText().trim());

            // Validate user input
            if (name.isEmpty() || pin < 1000 || pin > 9999) {
                JOptionPane.showMessageDialog(this, "Invalid input. Check your entries.");
                return;
            }

            // Register new account
            if (manager.register(name, pin, deposit)) {
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
                // Clear form fields
                regNameField.setText("");
                regPinField.setText("");
                regDepositField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "PIN already exists! Choose a different one.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric values for PIN and Deposit.");
        }
    }

    // ------------------- DASHBOARD SCREEN -------------------
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top section (Welcome text + Logout)
        JPanel top = new JPanel(new BorderLayout());
        lblWelcomeName = new JLabel("", SwingConstants.LEFT);
        lblWelcomeName.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(lblWelcomeName, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        top.add(btnLogout, BorderLayout.EAST);
        btnLogout.addActionListener(e -> { currentAccount = null; cards.show(mainPanel, "WELCOME"); });
        panel.add(top, BorderLayout.NORTH);

        // Center: Controls on left | Mini-statement on right
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));

        // --- LEFT SIDE: Buttons ---
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

        lblBalance = new JLabel("Balance: ₹0.00");
        lblBalance.setFont(new Font("SansSerif", Font.PLAIN, 14));
        controls.add(lblBalance);
        controls.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton btnCheck = new JButton("Check Balance");
        JButton btnDeposit = new JButton("Deposit");
        JButton btnWithdraw = new JButton("Withdraw");
        JButton btnMini = new JButton("Mini Statement");
        JButton btnChangePin = new JButton("Change PIN");

        // Add all buttons with spacing
        controls.add(btnCheck);
        controls.add(Box.createRigidArea(new Dimension(0, 6)));
        controls.add(btnDeposit);
        controls.add(Box.createRigidArea(new Dimension(0, 6)));
        controls.add(btnWithdraw);
        controls.add(Box.createRigidArea(new Dimension(0, 6)));
        controls.add(btnMini);
        controls.add(Box.createRigidArea(new Dimension(0, 6)));
        controls.add(btnChangePin);
        center.add(controls);

        // --- RIGHT SIDE: Mini Statement Area ---
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Mini Statement (last 5)"));
        miniStatementArea = new JTextArea();
        miniStatementArea.setEditable(false);
        right.add(new JScrollPane(miniStatementArea), BorderLayout.CENTER);
        center.add(right);
        panel.add(center, BorderLayout.CENTER);

        // Add Clear button under mini statement
        JButton btnClearStatement = new JButton("Clear Statement");
        right.add(btnClearStatement, BorderLayout.SOUTH);
        btnClearStatement.addActionListener(e -> miniStatementArea.setText(""));


        // Attach button actions
        btnCheck.addActionListener(e -> updateBalanceLabel());
        btnDeposit.addActionListener(e -> handleDeposit());
        btnWithdraw.addActionListener(e -> handleWithdraw());
        btnMini.addActionListener(e -> showMiniStatement());
        btnChangePin.addActionListener(e -> handleChangePin());

        return panel;
    }

    // Update balance label on dashboard
    private void updateBalanceLabel() {
        lblBalance.setText(String.format("Balance: ₹%.2f", currentAccount.getBalance()));
    }

    // Handle deposit button
    private void handleDeposit() {
        String input = JOptionPane.showInputDialog(this, "Enter amount to deposit:");
        if (input == null) return; // Cancel clicked

        try {
            double amt = Double.parseDouble(input);
            if (amt <= 0) {
                JOptionPane.showMessageDialog(this, "Enter a positive amount.");
                return;
            }
            currentAccount.deposit(amt);
            manager.save();
            updateBalanceLabel();
            showMiniStatement();
            JOptionPane.showMessageDialog(this, "Deposit successful!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount entered.");
        }
    }

    // Handle withdrawal button
    private void handleWithdraw() {
        String input = JOptionPane.showInputDialog(this, "Enter amount to withdraw:");
        if (input == null) return;

        try {
            double amt = Double.parseDouble(input);
            if (!currentAccount.withdraw(amt)) {
                JOptionPane.showMessageDialog(this, "Insufficient balance or invalid amount.");
                return;
            }
            manager.save();
            updateBalanceLabel();
            showMiniStatement();
            JOptionPane.showMessageDialog(this, "Withdrawal successful!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount entered.");
        }
    }

    // Show mini statement (last 5 transactions) - FIXED
private void showMiniStatement() {
    if (currentAccount == null) return;

    // Get the last 5 unique transactions
    List<String> history = currentAccount.getMiniStatement();

    // Always clear the area before writing
    miniStatementArea.setText("");

    // Append each line once
    for (String line : history) {
        miniStatementArea.append(line + "\n");
    }

    // Ensure caret stays at top after update
    miniStatementArea.setCaretPosition(0);
}


    // Change account PIN
    private void handleChangePin() {
        try {
            int currentPin = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter current PIN:"));
            int newPin = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter new PIN:"));

            if (manager.changePin(currentAccount, currentPin, newPin)) {
                JOptionPane.showMessageDialog(this, "PIN changed successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed! Check your current PIN or new PIN availability.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid PIN entered.");
        }
    }

    // Program entry point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ATMGUI().setVisible(true));
    }
}
