// File: AccountManager.java
// -------------------------
// This class handles storing, loading, and managing multiple Account objects.
// It reads/writes account data to a binary file (accounts.dat).

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AccountManager {
    private static final String DATA_FILE = "accounts.dat";  // File where account data is saved
    private Map<Integer, Account> accounts;                  // Stores all accounts (PIN → Account)

    // Constructor loads existing accounts when program starts
    public AccountManager() {
        load();
    }

    // Loads accounts from file (if file exists)
    @SuppressWarnings("unchecked")
    private void load() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            accounts = (Map<Integer, Account>) in.readObject();
        } catch (Exception e) {
            // If file not found or error occurs, create a new empty map
            accounts = new HashMap<>();
        }
    }

    // Saves all account data to file
    public synchronized void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(accounts);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Registers a new account (returns false if PIN already exists)
    public synchronized boolean register(String name, int pin, double initialDeposit) {
        if (accounts.containsKey(pin)) return false; // PIN must be unique
        Account acc = new Account(name, pin, initialDeposit);
        accounts.put(pin, acc);
        save(); // Save immediately after registration
        return true;
    }

    // Login method: returns Account object if PIN matches
    public Account login(int pin) {
        return accounts.get(pin);
    }

    // Change account PIN if current PIN matches and new PIN is available
    public boolean changePin(Account account, int currentPin, int newPin) {
        if (account.getPin() != currentPin) return false; // wrong current PIN
        if (accounts.containsKey(newPin)) return false;   // new PIN already taken
        accounts.remove(account.getPin());
        account.setPin(newPin);
        accounts.put(newPin, account);
        save();
        return true;
    }
}
