import java.math.BigDecimal;
import java.security.MessageDigest;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.io.*;
import java.util.regex.Pattern;

public class BankSystemIntegrated {

    private static final String URL = "jdbc:mysql://localhost:3306/banking_simulator";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "74705";
    private static Scanner s = new Scanner(System.in);

    private static final Pattern emailP = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern phoneP = Pattern.compile("^\\d{10}$");
    private static final Pattern strongPwP = Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");

    private static AccountManager accountManager = new AccountManager();
    private static TransactionLogger transactionLogger = new TransactionLogger();
    private static AdminManager adminManager = new AdminManager();

    public static void main(String[] args) {
        System.out.println("Welcome to Banking Simulator System");

        try (Connection c = DriverManager.getConnection(URL, DB_USER, DB_PASS)) {
            System.out.println("Database connected successfully!");

            // Initialize database schema
            initializeDatabase(c);

            // Load existing accounts from database
            accountManager.loadAccountsFromDatabase(c);

            runMainMenu(c);

        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            logError("Database connection error", e);
        } catch (Exception e) {
            System.out.println("System initialization failed: " + e.getMessage());
            logError("System initialization error", e);
        } finally {
            System.out.println("Thank you for using our bank. Goodbye!");
        }
    }
    private static boolean isValidHolderName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        // Only alphabets and spaces allowed, must be at least 2 characters
        return name.matches("^[a-zA-Z ]{2,}$");
    }
    private static boolean isValidAccountType(String accountType) {
        return "SAVINGS".equalsIgnoreCase(accountType) || "CURRENT".equalsIgnoreCase(accountType);
    }

    private static void runMainMenu(Connection c) {
        int ch;
        do {
            System.out.println("\n=== Banking System Menu ===");
            System.out.println("1. Create Account");
            System.out.println("2. Login to Account");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            try {
                while (!s.hasNextInt()) {
                    System.out.print("Invalid input! Enter a number: ");
                    s.next();
                }
                ch = s.nextInt();
                s.nextLine();

                switch (ch) {
                    case 1 -> createAccount(c);
                    case 2 -> loginToAccount(c);
                    case 3 -> adminLogin(c);
                    case 4 -> { return; }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error in menu: " + e.getMessage());
                logError("Menu error", e);
                s.nextLine(); // Clear buffer
                ch = 0;
            }
        } while (ch != 4);
    }

    private static void loginToAccount(Connection c) {
        try {
            System.out.print("Enter Account Number: ");
            String accountNumber = s.nextLine().trim();

            System.out.print("Enter Password: ");
            String password = s.nextLine();

            if (verifyPassword(c, accountNumber, password)) {
                runAccountMenu(c, accountNumber);
            } else {
                System.out.println("Login failed! Invalid account number or password.");
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            logError("Login error", e);
        }
    }

    private static void adminLogin(Connection c) {
        try {
            System.out.print("Enter Admin Username: ");
            String username = s.nextLine().trim();

            System.out.print("Enter Admin Password: ");
            String password = s.nextLine();

            if (adminManager.verifyAdmin(username, password)) {
                runAdminMenu(c);
            } else {
                System.out.println("Invalid admin credentials!");
            }
        } catch (Exception e) {
            System.out.println("Admin login error: " + e.getMessage());
            logError("Admin login error", e);
        }
    }

    private static void runAdminMenu(Connection c) {
        int ch;
        do {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. List All Accounts");
            System.out.println("2. Search Account by Number");
            System.out.println("3. Search Account by Name");
            System.out.println("4. View System Statistics");
            System.out.println("5. View All Transactions");
            System.out.println("6. Manage Selected Account");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");

            try {
                while (!s.hasNextInt()) {
                    System.out.print("Invalid input! Enter a number: ");
                    s.next();
                }
                ch = s.nextInt();
                s.nextLine();

                switch (ch) {
                    case 1 -> listAllAccounts(c);
                    case 2 -> searchAccountByNumber(c);
                    case 3 -> searchAccountByName(c);
                    case 4 -> viewSystemStatistics(c);
                    case 5 -> viewAllTransactions(c);
                    case 6 -> manageSelectedAccount(c);
                    case 7 -> {
                        System.out.println("Admin logged out successfully!");
                        return;
                    }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error in admin menu: " + e.getMessage());
                logError("Admin menu error", e);
                s.nextLine();
                ch = 0;
            }
        } while (ch != 7);
    }

    private static void runAccountMenu(Connection c, String accountNumber) {
        int ch;
        do {
            System.out.println("\n=== Account Menu ===");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. View My Transaction History");
            System.out.println("6. View My Account Details");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");

            try {
                while (!s.hasNextInt()) {
                    System.out.print("Invalid input! Enter a number: ");
                    s.next();
                }
                ch = s.nextInt();
                s.nextLine();

                switch (ch) {
                    case 1 -> checkBalance(c, accountNumber);
                    case 2 -> depositMoney(c, accountNumber);
                    case 3 -> withdrawMoney(c, accountNumber);
                    case 4 -> transferMoney(c, accountNumber);
                    case 5 -> viewMyTransactionHistory(c, accountNumber);
                    case 6 -> viewAccountDetails(c, accountNumber);
                    case 7 -> {
                        System.out.println("Logged out successfully!");
                        return;
                    }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error in account menu: " + e.getMessage());
                logError("Account menu error", e);
                s.nextLine();
                ch = 0;
            }
        } while (ch != 7);
    }

    private static void manageSelectedAccount(Connection c) {
        try {
            System.out.print("Enter Account Number to manage: ");
            String accountNumber = s.nextLine().trim();

            Account account = accountManager.getAccount(accountNumber);
            if (account == null) {
                System.out.println("Account not found!");
                return;
            }

            runAccountManagementMenu(c, accountNumber);
        } catch (Exception e) {
            System.out.println("Error managing account: " + e.getMessage());
            logError("Account management error", e);
        }
    }

    private static void runAccountManagementMenu(Connection c, String accountNumber) {
        int ch;
        do {
            System.out.println("\n=== Managing Account: " + accountNumber + " ===");
            System.out.println("1. View Account Details");
            System.out.println("2. View Current Balance");
            System.out.println("3. View Transaction History");
            System.out.println("4. Force Deposit");
            System.out.println("5. Force Withdrawal");
            System.out.println("6. Update Account Information");
            System.out.println("7. Delete Account");
            System.out.println("8. Freeze/Unfreeze Account");
            System.out.println("9. Back to Admin Menu");
            System.out.print("Enter your choice: ");

            try {
                while (!s.hasNextInt()) {
                    System.out.print("Invalid input! Enter a number: ");
                    s.next();
                }
                ch = s.nextInt();
                s.nextLine();

                switch (ch) {
                    case 1 -> viewFullAccountDetails(c, accountNumber);
                    case 2 -> viewBalanceForAdmin(c, accountNumber);
                    case 3 -> viewTransactionHistoryForAdmin(c, accountNumber);
                    case 4 -> forceDeposit(c, accountNumber);
                    case 5 -> forceWithdrawal(c, accountNumber);
                    case 6 -> updateAccountInformation(c, accountNumber);
                    case 7 -> deleteAccount(c, accountNumber);
                    case 8 -> toggleAccountStatus(c, accountNumber);
                    case 9 -> { return; }
                    default -> System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error in account management: " + e.getMessage());
                logError("Account management error", e);
                s.nextLine();
                ch = 0;
            }
        } while (ch != 9);
    }

    private static void initializeDatabase(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            // Create accounts table if not exists
            st.execute("CREATE TABLE IF NOT EXISTS accounts (" +
                    "account_number VARCHAR(32) PRIMARY KEY, " +
                    "holder_name VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(255) NOT NULL, " +
                    "phone VARCHAR(20) NOT NULL, " +
                    "ifsc VARCHAR(20) NOT NULL, " +
                    "balance DECIMAL(19,4) NOT NULL DEFAULT 0.00, " +
                    "password_hash VARCHAR(255) NOT NULL, " +
                    "account_type VARCHAR(20) DEFAULT 'SAVINGS', " +
                    "status VARCHAR(20) DEFAULT 'ACTIVE', " +
                    "last_activity DATETIME, " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Create transactions table for database transaction logging
            st.execute("CREATE TABLE IF NOT EXISTS transactions (" +
                    "transaction_id VARCHAR(36) PRIMARY KEY, " +
                    "transaction_type ENUM('DEPOSIT', 'WITHDRAW', 'TRANSFER') NOT NULL, " +
                    "from_account VARCHAR(32), " +
                    "to_account VARCHAR(32), " +
                    "amount DECIMAL(19,4) NOT NULL, " +
                    "description TEXT, " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (from_account) REFERENCES accounts(account_number), " +
                    "FOREIGN KEY (to_account) REFERENCES accounts(account_number))");

            // Create admin table
            st.execute("CREATE TABLE IF NOT EXISTS admin_users (" +
                    "username VARCHAR(50) PRIMARY KEY, " +
                    "password_hash VARCHAR(255) NOT NULL, " +
                    "full_name VARCHAR(100) NOT NULL, " +
                    "role VARCHAR(20) DEFAULT 'ADMIN', " +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Insert default admin user if not exists
            st.execute("INSERT IGNORE INTO admin_users (username, password_hash, full_name, role) VALUES " +
                    "('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'System Administrator', 'SUPER_ADMIN')");
            // Default password: 'admin' (SHA-256 hash)

            System.out.println("Database initialized successfully!");
        } catch (SQLException e) {
            logError("Database initialization error", e);
            throw e;
        }
    }

    private static void createAccount(Connection c) {
        try {
            System.out.print("Enter Account Number: ");
            String accountNumber = s.nextLine().trim();

            // Check if account already exists
            if (accountManager.getAccount(accountNumber) != null) {
                throw new BankException("Account already exists!");
            }

            // Modified holder name validation - only alphabets and spaces allowed
            System.out.print("Enter Holder Name: ");
            String holderName = s.nextLine().trim();
            while (!isValidHolderName(holderName)) {
                System.out.print("Invalid name! Use only alphabets and spaces: ");
                holderName = s.nextLine().trim();
            }

            System.out.print("Enter IFSC Code: ");
            String ifsc = s.nextLine().trim();
            if (ifsc.isEmpty()) {
                throw new BankException("IFSC code cannot be empty!");
            }

            System.out.print("Enter Phone (10 digits): ");
            String phone = s.nextLine().trim();
            while (!phoneP.matcher(phone).matches()) {
                System.out.print("Invalid phone! Enter 10 digit phone: ");
                phone = s.nextLine().trim();
            }

            System.out.print("Enter Email: ");
            String email = s.nextLine().trim();
            while (!emailP.matcher(email).matches()) {
                System.out.print("Invalid email! Enter again: ");
                email = s.nextLine().trim();
            }

            // Modified account type validation - must be exactly SAVINGS or CURRENT
            System.out.print("Enter Account Type (SAVINGS/CURRENT): ");
            String accountType = s.nextLine().trim().toUpperCase();
            while (!isValidAccountType(accountType)) {
                System.out.print("Invalid account type! Enter exactly 'SAVINGS' or 'CURRENT': ");
                accountType = s.nextLine().trim().toUpperCase();
            }

            System.out.print("Enter Initial Deposit: ");
            BigDecimal balance = getValidAmount();

            String password1, password2;
            boolean passwordsMatch = false;
            int attemptCount = 0;
            final int MAX_ATTEMPTS = 3;

            do {
                System.out.print("Set Password (min8, upper, lower, digit, symbol): ");
                password1 = s.nextLine();

                // Validate password strength
                if (!strongPwP.matcher(password1).matches()) {
                    System.out.println("Weak password! Must have min 8 chars, uppercase, lowercase, digit and symbol.");
                    continue;
                }

                System.out.print("Confirm Password: ");
                password2 = s.nextLine();

                if (password1.equals(password2)) {
                    passwordsMatch = true;
                } else {
                    attemptCount++;
                    if (attemptCount < MAX_ATTEMPTS) {
                        System.out.println("Passwords do not match! Please try again. (" +
                                (MAX_ATTEMPTS - attemptCount) + " attempts remaining)");
                    } else {
                        System.out.println("Maximum password confirmation attempts reached. Account creation cancelled.");
                        return;
                    }
                }
            } while (!passwordsMatch && attemptCount < MAX_ATTEMPTS);

            String passwordHash = hash(password1);

            // Create account in memory and database
            Account account = new Account(accountNumber, holderName, email, balance);
            account.setPhone(phone);
            account.setIfsc(ifsc);
            account.setAccountType(accountType);

            boolean success = accountManager.createAccount(c, account, passwordHash);
            if (success) {
                // Log the initial deposit transaction
                transactionLogger.logTransactionToDB(c,
                        TransactionType.DEPOSIT,
                        null,
                        accountNumber,
                        balance,
                        "Initial deposit - Account creation"
                );
                System.out.println("Account created successfully!");
            } else {
                throw new BankException("Failed to create account!");
            }

        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error creating account: " + e.getMessage());
            logError("Account creation error", e);
        }
    }

    private static void checkBalance(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account != null) {
                if ("FROZEN".equals(account.getStatus())) {
                    throw new BankException("Account is frozen. Please contact administrator.");
                }
                System.out.println("Current Balance: " + account.getBalance());
            } else {
                throw new BankException("Account not found!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error checking balance: " + e.getMessage());
            logError("Balance check error", e);
        }
    }

    private static void depositMoney(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account != null && "FROZEN".equals(account.getStatus())) {
                throw new BankException("Account is frozen. Cannot perform transactions.");
            }

            System.out.print("Enter amount to deposit: ");
            BigDecimal amount = getValidAmount();

            boolean success = accountManager.deposit(c, accountNumber, amount);
            if (success) {
                transactionLogger.logTransactionToDB(c,
                        TransactionType.DEPOSIT,
                        null,
                        accountNumber,
                        amount,
                        "Cash deposit"
                );
                System.out.println("Deposit successful!");
                System.out.println("New Balance: " + accountManager.getAccount(accountNumber).getBalance());
            } else {
                throw new BankException("Deposit failed!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error depositing money: " + e.getMessage());
            logError("Deposit error", e);
        }
    }

    private static void withdrawMoney(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account != null && "FROZEN".equals(account.getStatus())) {
                throw new BankException("Account is frozen. Cannot perform transactions.");
            }

            System.out.print("Enter amount to withdraw: ");
            BigDecimal amount = getValidAmount();

            boolean success = accountManager.withdraw(c, accountNumber, amount);
            if (success) {
                transactionLogger.logTransactionToDB(c,
                        TransactionType.WITHDRAW,
                        accountNumber,
                        null,
                        amount,
                        "Cash withdrawal"
                );
                System.out.println("Withdrawal successful!");
                System.out.println("New Balance: " + accountManager.getAccount(accountNumber).getBalance());
            } else {
                throw new BankException("Withdrawal failed! Check your balance.");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error withdrawing money: " + e.getMessage());
            logError("Withdrawal error", e);
        }
    }

    private static void transferMoney(Connection c, String fromAccount) {
        try {
            Account fromAcc = accountManager.getAccount(fromAccount);
            if (fromAcc != null && "FROZEN".equals(fromAcc.getStatus())) {
                throw new BankException("Your account is frozen. Cannot perform transactions.");
            }

            System.out.print("Enter Recipient Account Number: ");
            String toAccount = s.nextLine().trim();

            Account recipient = accountManager.getAccount(toAccount);
            if (recipient == null) {
                throw new BankException("Recipient account not found!");
            }
            if ("FROZEN".equals(recipient.getStatus())) {
                throw new BankException("Recipient account is frozen. Cannot transfer funds.");
            }

            System.out.print("Enter amount to transfer: ");
            BigDecimal amount = getValidAmount();

            boolean success = accountManager.transfer(c, fromAccount, toAccount, amount);
            if (success) {
                transactionLogger.logTransactionToDB(c,
                        TransactionType.TRANSFER,
                        fromAccount,
                        toAccount,
                        amount,
                        "Fund transfer"
                );
                System.out.println("Transfer successful!");
                System.out.println("New Balance: " + accountManager.getAccount(fromAccount).getBalance());
            } else {
                throw new BankException("Transfer failed! Check your balance.");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error transferring money: " + e.getMessage());
            logError("Transfer error", e);
        }
    }

    private static void listAllAccounts(Connection c) {
        try {
            List<Account> accounts = accountManager.listAllAccounts(c);
            if (accounts.isEmpty()) {
                System.out.println("No accounts found!");
                return;
            }

            System.out.println("\n=== All Accounts ===");
            System.out.printf("%-15s %-20s %-25s %-12s %-15s %-10s %-10s%n",
                    "Account No", "Holder Name", "Email", "Phone", "Balance", "Type", "Status");
            System.out.println("---------------------------------------------------------------------------------------------------");

            for (Account account : accounts) {
                System.out.printf("%-15s %-20s %-25s %-12s %-15.2f %-10s %-10s%n",
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getEmail().length() > 23 ? account.getEmail().substring(0, 20) + "..." : account.getEmail(),
                        account.getPhone(),
                        account.getBalance(),
                        account.getAccountType(),
                        account.getStatus());
            }

            System.out.println("Total Accounts: " + accounts.size());
        } catch (Exception e) {
            System.out.println("Error listing accounts: " + e.getMessage());
            logError("List accounts error", e);
        }
    }

    private static void searchAccountByNumber(Connection c) {
        try {
            System.out.print("Enter Account Number to search: ");
            String accountNumber = s.nextLine().trim();

            Account account = accountManager.getAccountFromDB(c, accountNumber);
            if (account != null) {
                viewFullAccountDetails(c, accountNumber);
            } else {
                System.out.println("Account not found!");
            }
        } catch (Exception e) {
            System.out.println("Error searching account: " + e.getMessage());
            logError("Account search error", e);
        }
    }

    private static void searchAccountByName(Connection c) {
        try {
            System.out.print("Enter Holder Name to search: ");
            String holderName = s.nextLine().trim();

            List<Account> accounts = accountManager.searchAccountsByName(c, holderName);
            if (accounts.isEmpty()) {
                System.out.println("No accounts found with that name!");
                return;
            }

            System.out.println("\n=== Search Results ===");
            for (Account account : accounts) {
                System.out.printf("Account: %s, Holder: %s, Email: %s, Balance: %.2f, Status: %s%n",
                        account.getAccountNumber(),
                        account.getHolderName(),
                        account.getEmail(),
                        account.getBalance(),
                        account.getStatus());
            }
        } catch (Exception e) {
            System.out.println("Error searching accounts: " + e.getMessage());
            logError("Account search error", e);
        }
    }

    private static void viewSystemStatistics(Connection c) {
        try {
            adminManager.viewSystemStatistics(c);
        } catch (Exception e) {
            System.out.println("Error viewing statistics: " + e.getMessage());
            logError("Statistics error", e);
        }
    }

    private static void viewAllTransactions(Connection c) {
        try {
            transactionLogger.printAllTransactionsFromDB(c);
        } catch (Exception e) {
            System.out.println("Error viewing transactions: " + e.getMessage());
            logError("Transactions view error", e);
        }
    }

    private static void viewMyTransactionHistory(Connection c, String accountNumber) {
        try {
            System.out.println("\n=== My Transaction History ===");
            transactionLogger.printUserTransactionHistoryFromDB(c, accountNumber);
        } catch (Exception e) {
            System.out.println("Error viewing transaction history: " + e.getMessage());
            logError("Transaction history error", e);
        }
    }

    private static void viewAccountDetails(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account != null) {
                System.out.println("\n=== Account Details ===");
                System.out.println("Account Number: " + account.getAccountNumber());
                System.out.println("Holder Name: " + account.getHolderName());
                System.out.println("Email: " + account.getEmail());
                System.out.println("Phone: " + account.getPhone());
                System.out.println("IFSC Code: " + account.getIfsc());
                System.out.println("Account Type: " + account.getAccountType());
                System.out.println("Balance: " + account.getBalance());
                System.out.println("Status: " + account.getStatus());
                System.out.println("Account Created: " + account.getCreatedAt());
            } else {
                throw new BankException("Account not found!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error viewing account details: " + e.getMessage());
            logError("Account details error", e);
        }
    }

    private static void viewFullAccountDetails(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccountFromDB(c, accountNumber);
            if (account != null) {
                System.out.println("\n=== Full Account Details ===");
                System.out.println("Account Number: " + account.getAccountNumber());
                System.out.println("Holder Name: " + account.getHolderName());
                System.out.println("Email: " + account.getEmail());
                System.out.println("Phone: " + account.getPhone());
                System.out.println("IFSC Code: " + account.getIfsc());
                System.out.println("Account Type: " + account.getAccountType());
                System.out.println("Balance: " + account.getBalance());
                System.out.println("Status: " + account.getStatus());
                System.out.println("Last Activity: " + account.getLastActivity());
                System.out.println("Account Created: " + account.getCreatedAt());

                // Show recent transactions
                System.out.println("\n=== Recent Transactions ===");
                transactionLogger.printUserTransactionHistoryFromDB(c, accountNumber);
            } else {
                throw new BankException("Account not found!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error viewing account details: " + e.getMessage());
            logError("Account details error", e);
        }
    }

    private static void viewBalanceForAdmin(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account != null) {
                System.out.println("Current Balance for account " + accountNumber + ": " + account.getBalance());
            } else {
                throw new BankException("Account not found!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error checking balance: " + e.getMessage());
            logError("Balance check error", e);
        }
    }

    private static void viewTransactionHistoryForAdmin(Connection c, String accountNumber) {
        try {
            System.out.println("\n=== Transaction History for Account: " + accountNumber + " ===");
            transactionLogger.printUserTransactionHistoryFromDB(c, accountNumber);
        } catch (Exception e) {
            System.out.println("Error viewing transaction history: " + e.getMessage());
            logError("Transaction history error", e);
        }
    }

    private static void forceDeposit(Connection c, String accountNumber) {
        try {
            System.out.print("Enter amount to deposit: ");
            BigDecimal amount = getValidAmount();

            System.out.print("Enter description for this deposit: ");
            String description = s.nextLine().trim();

            boolean success = accountManager.deposit(c, accountNumber, amount);
            if (success) {
                transactionLogger.logTransactionToDB(c,
                        TransactionType.DEPOSIT,
                        null,
                        accountNumber,
                        amount,
                        "ADMIN: " + description
                );
                System.out.println("Force deposit successful!");
                System.out.println("New Balance: " + accountManager.getAccount(accountNumber).getBalance());
            } else {
                throw new BankException("Force deposit failed!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error in force deposit: " + e.getMessage());
            logError("Force deposit error", e);
        }
    }

    private static void forceWithdrawal(Connection c, String accountNumber) {
        try {
            System.out.print("Enter amount to withdraw: ");
            BigDecimal amount = getValidAmount();

            System.out.print("Enter description for this withdrawal: ");
            String description = s.nextLine().trim();

            boolean success = accountManager.withdraw(c, accountNumber, amount);
            if (success) {
                transactionLogger.logTransactionToDB(c,
                        TransactionType.WITHDRAW,
                        accountNumber,
                        null,
                        amount,
                        "ADMIN: " + description
                );
                System.out.println("Force withdrawal successful!");
                System.out.println("New Balance: " + accountManager.getAccount(accountNumber).getBalance());
            } else {
                throw new BankException("Force withdrawal failed!");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error in force withdrawal: " + e.getMessage());
            logError("Force withdrawal error", e);
        }
    }

    private static void updateAccountInformation(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccountFromDB(c, accountNumber);
            if (account == null) {
                throw new BankException("Account not found!");
            }

            System.out.println("\nCurrent Information:");
            System.out.println("1. Holder Name: " + account.getHolderName());
            System.out.println("2. Email: " + account.getEmail());
            System.out.println("3. Phone: " + account.getPhone());
            System.out.println("4. IFSC Code: " + account.getIfsc());
            System.out.println("5. Account Type: " + account.getAccountType());

            System.out.print("\nEnter field number to update (1-5) or 0 to cancel: ");
            int field = s.nextInt();
            s.nextLine();

            switch (field) {
                case 1 -> {
                    System.out.print("Enter new Holder Name: ");
                    String newName = s.nextLine().trim();
                    while (!isValidHolderName(newName)) {
                        System.out.print("Invalid name! Use only alphabets and spaces: ");
                        newName = s.nextLine().trim();
                    }
                    if (adminManager.updateAccountField(c, accountNumber, "holder_name", newName)) {
                        System.out.println("Holder name updated successfully!");
                    }
                }
                case 2 -> {
                    System.out.print("Enter new Email: ");
                    String newEmail = s.nextLine().trim();
                    if (emailP.matcher(newEmail).matches()) {
                        if (adminManager.updateAccountField(c, accountNumber, "email", newEmail)) {
                            System.out.println("Email updated successfully!");
                        }
                    } else {
                        System.out.println("Invalid email format!");
                    }
                }
                case 3 -> {
                    System.out.print("Enter new Phone: ");
                    String newPhone = s.nextLine().trim();
                    if (phoneP.matcher(newPhone).matches()) {
                        if (adminManager.updateAccountField(c, accountNumber, "phone", newPhone)) {
                            System.out.println("Phone updated successfully!");
                        }
                    } else {
                        System.out.println("Invalid phone number!");
                    }
                }
                case 4 -> {
                    System.out.print("Enter new IFSC Code: ");
                    String newIfsc = s.nextLine().trim();
                    if (adminManager.updateAccountField(c, accountNumber, "ifsc", newIfsc)) {
                        System.out.println("IFSC Code updated successfully!");
                    }
                }
                case 5 -> {
                    // Fixed account type validation - must be exactly SAVINGS or CURRENT
                    System.out.print("Enter new Account Type (SAVINGS/CURRENT): ");
                    String newType = s.nextLine().trim().toUpperCase();
                    while (!isValidAccountType(newType)) {
                        System.out.print("Invalid account type! Enter exactly 'SAVINGS' or 'CURRENT': ");
                        newType = s.nextLine().trim().toUpperCase();
                    }
                    if (adminManager.updateAccountField(c, accountNumber, "account_type", newType)) {
                        System.out.println("Account type updated successfully!");
                    }
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid field number!");
            }

            // Reload account data
            accountManager.loadAccountsFromDatabase(c);

        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error updating account information: " + e.getMessage());
            logError("Account update error", e);
        }
    }

    private static void deleteAccount(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account == null) {
                throw new BankException("Account not found!");
            }

            System.out.println("\n=== Account to be Deleted ===");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Holder Name: " + account.getHolderName());
            System.out.println("Balance: " + account.getBalance());

            System.out.print("\nAre you sure you want to delete this account? (yes/no): ");
            String confirmation = s.nextLine().trim();

            if ("yes".equalsIgnoreCase(confirmation)) {
                boolean success = adminManager.deleteAccount(c, accountNumber);
                if (success) {
                    System.out.println("Account deleted successfully!");
                    accountManager.loadAccountsFromDatabase(c); // Reload accounts
                } else {
                    throw new BankException("Failed to delete account!");
                }
            } else {
                System.out.println("Account deletion cancelled.");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error deleting account: " + e.getMessage());
            logError("Account deletion error", e);
        }
    }

    private static void toggleAccountStatus(Connection c, String accountNumber) {
        try {
            Account account = accountManager.getAccount(accountNumber);
            if (account == null) {
                throw new BankException("Account not found!");
            }

            String newStatus = "ACTIVE".equals(account.getStatus()) ? "FROZEN" : "ACTIVE";
            String action = "ACTIVE".equals(account.getStatus()) ? "freeze" : "unfreeze";

            System.out.print("Are you sure you want to " + action + " account " + accountNumber + "? (yes/no): ");
            String confirmation = s.nextLine().trim();

            if ("yes".equalsIgnoreCase(confirmation)) {
                boolean success = adminManager.updateAccountField(c, accountNumber, "status", newStatus);
                if (success) {
                    System.out.println("Account " + action + "d successfully!");
                    accountManager.loadAccountsFromDatabase(c); // Reload accounts
                } else {
                    throw new BankException("Failed to " + action + " account!");
                }
            } else {
                System.out.println("Operation cancelled.");
            }
        } catch (BankException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error toggling account status: " + e.getMessage());
            logError("Account status toggle error", e);
        }
    }

    private static BigDecimal getValidAmount() {
        while (true) {
            try {
                BigDecimal amount = new BigDecimal(s.nextLine().trim());
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.print("Amount must be greater than zero! Try again: ");
                    continue;
                }
                if (amount.scale() > 2) {
                    System.out.print("Amount can have maximum 2 decimal places! Try again: ");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.print("Invalid amount format! Please enter a valid number: ");
            } catch (Exception e) {
                System.out.print("Invalid amount! Please enter again: ");
            }
        }
    }

    private static boolean verifyPassword(Connection c, String accountNumber, String password) {
        try (PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) {
                    return false;
                }
                String storedHash = r.getString("password_hash");
                String inputHash = hash(password);
                return inputHash.equals(storedHash);
            }
        } catch (SQLException e) {
            logError("Password verification error", e);
            return false;
        }
    }

    private static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hash error", e);
        }
    }

    private static void logError(String message, Exception e) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("error_log.txt", true))) {
            pw.printf("%s: %s - %s%n", LocalDateTime.now(), message, e.getMessage());
            e.printStackTrace(pw);
        } catch (IOException ioException) {
            System.out.println("Failed to write to error log: " + ioException.getMessage());
        }
    }
}

// Custom Exception Class for Bank-specific exceptions
class BankException extends Exception {
    public BankException(String message) {
        super(message);
    }

    public BankException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Enhanced Account class with more fields
class Account {
    private String accountNumber;
    private String holderName;
    private String email;
    private BigDecimal balance;
    private LocalDateTime createdAt;
    private String phone;
    private String ifsc;
    private String accountType;
    private String status;
    private LocalDateTime lastActivity;

    public Account(String accountNumber, String holderName, String email, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.email = email;
        this.balance = balance;
        this.createdAt = LocalDateTime.now();
        this.status = "ACTIVE";
        this.accountType = "SAVINGS";
        this.lastActivity = LocalDateTime.now();
    }

    public void deposit(BigDecimal amount) throws BankException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankException("Deposit amount must be positive");
        }
        if (amount.scale() > 2) {
            throw new BankException("Amount cannot have more than 2 decimal places");
        }
        this.balance = this.balance.add(amount);
        this.lastActivity = LocalDateTime.now();
    }

    public void withdraw(BigDecimal amount) throws BankException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankException("Withdrawal amount must be positive");
        }
        if (amount.scale() > 2) {
            throw new BankException("Amount cannot have more than 2 decimal places");
        }
        if (amount.compareTo(balance) > 0) {
            throw new BankException("Insufficient balance. Available: " + balance);
        }
        this.balance = this.balance.subtract(amount);
        this.lastActivity = LocalDateTime.now();
    }

    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public String getEmail() { return email; }
    public BigDecimal getBalance() { return balance; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
}

// Transaction Type Enum
enum TransactionType {
    DEPOSIT, WITHDRAW, TRANSFER
}

// Transaction Record class
class TransactionRecord {
    private UUID txId;
    private TransactionType txType;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private String description;

    public TransactionRecord(TransactionType txType, String fromAccount, String toAccount, BigDecimal amount, String description) {
        this.txId = UUID.randomUUID();
        this.txType = txType;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
        this.description = description;
    }

    // Getters for CSV logging
    public UUID getTxId() { return txId; }
    public TransactionType getTxType() { return txType; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getDescription() { return description; }

    public boolean involvesAccount(String accountNumber) {
        return accountNumber.equals(fromAccount) || accountNumber.equals(toAccount);
    }
}

// AccountManager class
class AccountManager {
    private Map<String, Account> accounts = new HashMap<>();
    private AccountDao accountDao = new AccountDao();

    public boolean createAccount(Connection conn, Account account, String passwordHash) {
        try {
            // Create in database
            boolean dbSuccess = accountDao.createAccount(conn, account, passwordHash);
            if (dbSuccess) {
                // Add to memory
                accounts.put(account.getAccountNumber(), account);
                return true;
            }
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
        return false;
    }

    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public Account getAccountFromDB(Connection conn, String accountNumber) {
        try {
            return accountDao.findByAccountNumber(conn, accountNumber);
        } catch (SQLException e) {
            System.out.println("Error fetching account from DB: " + e.getMessage());
            return null;
        }
    }

    public List<Account> listAllAccounts(Connection conn) {
        try {
            return accountDao.listAllAccounts(conn);
        } catch (SQLException e) {
            System.out.println("Error listing accounts: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Account> searchAccountsByName(Connection conn, String holderName) {
        try {
            return accountDao.searchAccountsByName(conn, holderName);
        } catch (SQLException e) {
            System.out.println("Error searching accounts: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void loadAccountsFromDatabase(Connection conn) {
        try {
            List<Account> dbAccounts = accountDao.listAllAccounts(conn);
            accounts.clear();
            for (Account account : dbAccounts) {
                accounts.put(account.getAccountNumber(), account);
            }
            System.out.println("Loaded " + dbAccounts.size() + " accounts from database.");
        } catch (SQLException e) {
            System.out.println("Error loading accounts from database: " + e.getMessage());
        }
    }

    public boolean deposit(Connection conn, String accountNumber, BigDecimal amount) {
        try {
            Account account = accounts.get(accountNumber);
            if (account == null) {
                throw new BankException("Account not found!");
            }

            account.deposit(amount);
            // Update in database
            return accountDao.updateBalance(conn, accountNumber, account.getBalance());
        } catch (BankException e) {
            System.out.println("Error during deposit: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("Unexpected error during deposit: " + e.getMessage());
            return false;
        }
    }

    public boolean withdraw(Connection conn, String accountNumber, BigDecimal amount) {
        try {
            Account account = accounts.get(accountNumber);
            if (account == null) {
                throw new BankException("Account not found!");
            }

            account.withdraw(amount);
            // Update in database
            return accountDao.updateBalance(conn, accountNumber, account.getBalance());
        } catch (BankException e) {
            System.out.println("Error during withdrawal: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("Unexpected error during withdrawal: " + e.getMessage());
            return false;
        }
    }

    public boolean transfer(Connection conn, String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        try {
            Account fromAccount = accounts.get(fromAccountNumber);
            Account toAccount = accounts.get(toAccountNumber);

            if (fromAccount == null || toAccount == null) {
                throw new BankException("One or both accounts not found!");
            }

            if (fromAccountNumber.equals(toAccountNumber)) {
                throw new BankException("Cannot transfer to the same account!");
            }

            // Withdraw from source account
            fromAccount.withdraw(amount);
            // Deposit to target account
            toAccount.deposit(amount);

            // Update both accounts in database
            boolean success1 = accountDao.updateBalance(conn, fromAccountNumber, fromAccount.getBalance());
            boolean success2 = accountDao.updateBalance(conn, toAccountNumber, toAccount.getBalance());

            return success1 && success2;
        } catch (BankException e) {
            System.out.println("Error during transfer: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("Unexpected error during transfer: " + e.getMessage());
            return false;
        }
    }
}

// Admin Manager class for admin operations
class AdminManager {

    public boolean verifyAdmin(String username, String password) {
        // For demo purposes - in production, use secure authentication
        String adminHash = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918"; // 'admin'
        String userHash = "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8"; // 'password'

        String inputHash = hash(password);

        return ("admin".equals(username) && adminHash.equals(inputHash)) ||
                ("user".equals(username) && userHash.equals(inputHash));
    }

    public void viewSystemStatistics(Connection conn) {
        try {
            String sql = "SELECT " +
                    "COUNT(*) as total_accounts, " +
                    "SUM(balance) as total_balance, " +
                    "AVG(balance) as avg_balance, " +
                    "COUNT(CASE WHEN status = 'ACTIVE' THEN 1 END) as active_accounts, " +
                    "COUNT(CASE WHEN status = 'FROZEN' THEN 1 END) as frozen_accounts, " +
                    "COUNT(CASE WHEN account_type = 'SAVINGS' THEN 1 END) as savings_accounts, " +
                    "COUNT(CASE WHEN account_type = 'CURRENT' THEN 1 END) as current_accounts " +
                    "FROM accounts";

            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n=== System Statistics ===");
                    System.out.println("Total Accounts: " + rs.getInt("total_accounts"));
                    System.out.println("Total Balance: " + rs.getBigDecimal("total_balance"));
                    System.out.println("Average Balance: " + rs.getBigDecimal("avg_balance"));
                    System.out.println("Active Accounts: " + rs.getInt("active_accounts"));
                    System.out.println("Frozen Accounts: " + rs.getInt("frozen_accounts"));
                    System.out.println("Savings Accounts: " + rs.getInt("savings_accounts"));
                    System.out.println("Current Accounts: " + rs.getInt("current_accounts"));
                }
            }

            // Recent activity
            System.out.println("\n=== Recent Activity ===");
            String activitySql = "SELECT transaction_type, COUNT(*) as count FROM transactions " +
                    "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                    "GROUP BY transaction_type";

            try (PreparedStatement pstmt = conn.prepareStatement(activitySql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    System.out.println(rs.getString("transaction_type") + " transactions: " + rs.getInt("count"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching system statistics: " + e.getMessage());
        }
    }

    public boolean updateAccountField(Connection conn, String accountNumber, String field, String value) {
        try {
            String sql = "UPDATE accounts SET " + field + " = ? WHERE account_number = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, value);
                pstmt.setString(2, accountNumber);

                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error updating account field: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteAccount(Connection conn, String accountNumber) {
        try {
            // First delete related transactions
            String deleteTransactionsSQL = "DELETE FROM transactions WHERE from_account = ? OR to_account = ?";
            // Then delete account
            String deleteAccountSQL = "DELETE FROM accounts WHERE account_number = ?";

            conn.setAutoCommit(false);

            try (PreparedStatement pstmt1 = conn.prepareStatement(deleteTransactionsSQL)) {
                pstmt1.setString(1, accountNumber);
                pstmt1.setString(2, accountNumber);
                pstmt1.executeUpdate();
            }

            try (PreparedStatement pstmt2 = conn.prepareStatement(deleteAccountSQL)) {
                pstmt2.setString(1, accountNumber);
                int rowsAffected = pstmt2.executeUpdate();

                if (rowsAffected > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Error during rollback: " + ex.getMessage());
            }
            System.out.println("Error deleting account: " + e.getMessage());
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }

    private String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hash error", e);
        }
    }
}

// Enhanced TransactionLogger with database support
class TransactionLogger {
    private static final String CSV_FILE = "transactions.csv";

    public TransactionLogger() {
        initializeCSVFile();
    }

    private void initializeCSVFile() {
        try {
            File file = new File(CSV_FILE);
            if (!file.exists()) {
                try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE, true))) {
                    pw.println("TransactionID,Type,FromAccount,ToAccount,Amount,Timestamp,Description");
                }
                System.out.println("Transaction log file created: " + CSV_FILE);
            }
        } catch (IOException e) {
            System.out.println("Error initializing transaction log: " + e.getMessage());
        }
    }

    public void logTransaction(TransactionType txType, String fromAccount, String toAccount,
                               BigDecimal amount, String description) {
        TransactionRecord record = new TransactionRecord(txType, fromAccount, toAccount, amount, description);

        try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE, true))) {
            pw.printf("%s,%s,%s,%s,%.2f,%s,%s%n",
                    record.getTxId(),
                    record.getTxType(),
                    record.getFromAccount() != null ? record.getFromAccount() : "",
                    record.getToAccount() != null ? record.getToAccount() : "",
                    record.getAmount(),
                    record.getCreatedAt(),
                    record.getDescription());
        } catch (IOException e) {
            System.out.println("Error writing to transaction log: " + e.getMessage());
        }
    }

    public void logTransactionToDB(Connection conn, TransactionType txType, String fromAccount,
                                   String toAccount, BigDecimal amount, String description) {
        TransactionRecord record = new TransactionRecord(txType, fromAccount, toAccount, amount, description);

        String sql = "INSERT INTO transactions (transaction_id, transaction_type, from_account, to_account, amount, description, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getTxId().toString());
            pstmt.setString(2, record.getTxType().toString());
            pstmt.setString(3, record.getFromAccount());
            pstmt.setString(4, record.getToAccount());
            pstmt.setBigDecimal(5, record.getAmount());
            pstmt.setString(6, record.getDescription());
            pstmt.setTimestamp(7, Timestamp.valueOf(record.getCreatedAt()));

            pstmt.executeUpdate();

            // Also log to CSV for backup
            logTransaction(txType, fromAccount, toAccount, amount, description);
        } catch (SQLException e) {
            System.out.println("Error logging transaction to database: " + e.getMessage());
            // Fall back to CSV logging
            logTransaction(txType, fromAccount, toAccount, amount, description);
        }
    }

    public void printUserTransactionHistoryFromDB(Connection conn, String accountNumber) {
        String sql = "SELECT transaction_id, transaction_type, from_account, to_account, amount, description, created_at " +
                "FROM transactions WHERE from_account = ? OR to_account = ? ORDER BY created_at DESC LIMIT 20";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            pstmt.setString(2, accountNumber);

            try (ResultSet rs = pstmt.executeQuery()) {
                boolean foundTransactions = false;

                System.out.printf("%-15s %-10s %-15s %-15s %-10s %-20s %s%n",
                        "TransactionID", "Type", "From", "To", "Amount", "Timestamp", "Description");
                System.out.println("---------------------------------------------------------------------------------------------------");

                while (rs.next()) {
                    System.out.printf("%-15s %-10s %-15s %-15s %-10s %-20s %s%n",
                            rs.getString("transaction_id").substring(0, 8) + "...",
                            rs.getString("transaction_type"),
                            rs.getString("from_account") != null ? rs.getString("from_account") : "",
                            rs.getString("to_account") != null ? rs.getString("to_account") : "",
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("created_at"),
                            rs.getString("description"));
                    foundTransactions = true;
                }

                if (!foundTransactions) {
                    System.out.println("No transactions found for this account.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading transaction history from database: " + e.getMessage());
        }
    }

    public void printAllTransactionsFromDB(Connection conn) {
        String sql = "SELECT transaction_id, transaction_type, from_account, to_account, amount, description, created_at " +
                "FROM transactions ORDER BY created_at DESC LIMIT 50";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n=== All Transactions (Last 50) ===");
            System.out.printf("%-15s %-10s %-15s %-15s %-10s %-20s %s%n",
                    "TransactionID", "Type", "From", "To", "Amount", "Timestamp", "Description");
            System.out.println("---------------------------------------------------------------------------------------------------");

            boolean foundTransactions = false;
            while (rs.next()) {
                System.out.printf("%-15s %-10s %-15s %-15s %-10s %-20s %s%n",
                        rs.getString("transaction_id").substring(0, 8) + "...",
                        rs.getString("transaction_type"),
                        rs.getString("from_account") != null ? rs.getString("from_account") : "",
                        rs.getString("to_account") != null ? rs.getString("to_account") : "",
                        rs.getBigDecimal("amount"),
                        rs.getTimestamp("created_at"),
                        rs.getString("description"));
                foundTransactions = true;
            }

            if (!foundTransactions) {
                System.out.println("No transactions found.");
            }
        } catch (SQLException e) {
            System.out.println("Error reading all transactions from database: " + e.getMessage());
        }
    }
}

// Enhanced AccountDao class
class AccountDao {

    public boolean createAccount(Connection conn, Account account, String passwordHash) throws SQLException {
        String sql = "INSERT INTO accounts(account_number, holder_name, email, phone, ifsc, balance, password_hash, account_type, status, created_at) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, account.getAccountNumber());
            pstmt.setString(2, account.getHolderName());
            pstmt.setString(3, account.getEmail());
            pstmt.setString(4, account.getPhone());
            pstmt.setString(5, account.getIfsc());
            pstmt.setBigDecimal(6, account.getBalance());
            pstmt.setString(7, passwordHash);
            pstmt.setString(8, account.getAccountType());
            pstmt.setString(9, account.getStatus());
            pstmt.setTimestamp(10, Timestamp.valueOf(account.getCreatedAt()));

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new SQLException("Failed to create account in database: " + e.getMessage(), e);
        }
    }

    public Account findByAccountNumber(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT account_number, holder_name, email, phone, ifsc, balance, account_type, status, created_at, last_activity " +
                "FROM accounts WHERE account_number = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getString("account_number"),
                            rs.getString("holder_name"),
                            rs.getString("email"),
                            rs.getBigDecimal("balance")
                    );
                    account.setPhone(rs.getString("phone"));
                    account.setIfsc(rs.getString("ifsc"));
                    account.setAccountType(rs.getString("account_type"));
                    account.setStatus(rs.getString("status"));

                    Timestamp lastActivity = rs.getTimestamp("last_activity");
                    if (lastActivity != null) {
                        account.setLastActivity(lastActivity.toLocalDateTime());
                    }

                    return account;
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Failed to find account: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Account> listAllAccounts(Connection conn) throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT account_number, holder_name, email, phone, ifsc, balance, account_type, status, created_at " +
                "FROM accounts ORDER BY created_at DESC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Account account = new Account(
                        rs.getString("account_number"),
                        rs.getString("holder_name"),
                        rs.getString("email"),
                        rs.getBigDecimal("balance")
                );
                account.setPhone(rs.getString("phone"));
                account.setIfsc(rs.getString("ifsc"));
                account.setAccountType(rs.getString("account_type"));
                account.setStatus(rs.getString("status"));
                accounts.add(account);
            }
        } catch (SQLException e) {
            throw new SQLException("Failed to list accounts: " + e.getMessage(), e);
        }
        return accounts;
    }

    public List<Account> searchAccountsByName(Connection conn, String holderName) throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT account_number, holder_name, email, phone, ifsc, balance, account_type, status, created_at " +
                "FROM accounts WHERE holder_name LIKE ? ORDER BY holder_name";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + holderName + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Account account = new Account(
                            rs.getString("account_number"),
                            rs.getString("holder_name"),
                            rs.getString("email"),
                            rs.getBigDecimal("balance")
                    );
                    account.setPhone(rs.getString("phone"));
                    account.setIfsc(rs.getString("ifsc"));
                    account.setAccountType(rs.getString("account_type"));
                    account.setStatus(rs.getString("status"));
                    accounts.add(account);
                }
            }
       } catch (SQLException e) {
            throw new SQLException("Failed to search accounts: " + e.getMessage(), e);
        }
        return accounts;
    }

    public boolean updateBalance(Connection conn, String accountNumber, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ?, last_activity = CURRENT_TIMESTAMP WHERE account_number = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, newBalance);
            pstmt.setString(2, accountNumber);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new SQLException("Failed to update balance: " + e.getMessage(), e);
        }
    }
}
