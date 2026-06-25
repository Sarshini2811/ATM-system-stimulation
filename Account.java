// File: Account.java
// -------------------
// This class represents a single bank account.
// It stores account holder details, balance, and a transaction history.
// Implements Serializable so it can be saved to a file by AccountManager.

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;             // Account holder name
    private int pin;                 // Unique 4-digit PIN
    private double balance;          // Current account balance
    private List<String> transactions; // Stores transaction history

    // Constructor: initializes account and logs account creation
    public Account(String name, int pin, double balance) {
        this.name = name;
        this.pin = pin;
        this.balance = balance;
        this.transactions = new ArrayList<>();
        transactions.add("Account created with ₹" + balance);
    }

    // Getters and setters
    public String getName() { return name; }
    public int getPin() { return pin; }
    public void setPin(int newPin) { this.pin = newPin; }
    public double getBalance() { return balance; }

    // Deposit money into account
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactions.add("Deposited ₹" + amount);
        }
    }

    // Withdraw money from account if balance is sufficient
    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            transactions.add("Withdrew ₹" + amount);
            return true;
        }
        return false;
    }

    // Returns the last N transactions (for mini statement)
    public List<String> getRecentTransactions(int n) {
        int start = Math.max(transactions.size() - n, 0);
        return transactions.subList(start, transactions.size());
    }

    // Returns last 5 transactions (used by ATMGUI)
    public List<String> getMiniStatement() {
        return getRecentTransactions(5);
    }
}
