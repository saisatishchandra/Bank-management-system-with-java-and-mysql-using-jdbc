import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BankService {
    private Map<String, Account> accountsCache;
    
    public BankService() {
        this.accountsCache = new HashMap<>();
        loadAccounts();
    }
    
    private void loadAccounts() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM accounts")) {
            
            while (rs.next()) {
                Account account = new Account(
                    rs.getString("account_number"),
                    rs.getString("holder_name"),
                    rs.getDouble("balance")
                );
                accountsCache.put(account.getAccountNumber(), account);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public Account createAccount(String holderName, double initialDeposit) throws SQLException {
        String accountNumber = generateAccountNumber();
        Account account = new Account(accountNumber, holderName, initialDeposit);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO accounts (account_number, holder_name, balance) VALUES (?, ?, ?)")) {
            
            pstmt.setString(1, accountNumber);
            pstmt.setString(2, holderName);
            pstmt.setDouble(3, initialDeposit);
            pstmt.executeUpdate();
            
            accountsCache.put(accountNumber, account);
            
            // Record initial deposit transaction
            if (initialDeposit > 0) {
                recordTransaction(account, Transaction.TransactionType.DEPOSIT, 
                                initialDeposit, initialDeposit, null);
            }
            
            return account;
        }
    }
    
    public void deposit(String accountNumber, double amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        
        Account account = accountsCache.get(accountNumber);
        if (account == null) throw new IllegalArgumentException("Account not found");
        
        double newBalance = account.getBalance() + amount;
        updateBalance(accountNumber, newBalance);
        account.setBalance(newBalance);
        
        recordTransaction(account, Transaction.TransactionType.DEPOSIT, amount, newBalance, null);
    }
    
    public void withdraw(String accountNumber, double amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        
        Account account = accountsCache.get(accountNumber);
        if (account == null) throw new IllegalArgumentException("Account not found");
        if (account.getBalance() < amount) throw new IllegalArgumentException("Insufficient funds");
        
        double newBalance = account.getBalance() - amount;
        updateBalance(accountNumber, newBalance);
        account.setBalance(newBalance);
        
        recordTransaction(account, Transaction.TransactionType.WITHDRAW, amount, newBalance, null);
    }
    
    public void transfer(String fromAccount, String toAccount, double amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (fromAccount.equals(toAccount)) throw new IllegalArgumentException("Cannot transfer to same account");
        
        Account from = accountsCache.get(fromAccount);
        Account to = accountsCache.get(toAccount);
        
        if (from == null || to == null) throw new IllegalArgumentException("Account not found");
        if (from.getBalance() < amount) throw new IllegalArgumentException("Insufficient funds");
        
        Connection conn = DatabaseConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            
            // Withdraw from source
            double fromBalance = from.getBalance() - amount;
            updateBalance(fromAccount, fromBalance);
            from.setBalance(fromBalance);
            recordTransaction(from, Transaction.TransactionType.TRANSFER_OUT, amount, fromBalance, toAccount);
            
            // Deposit to destination
            double toBalance = to.getBalance() + amount;
            updateBalance(toAccount, toBalance);
            to.setBalance(toBalance);
            recordTransaction(to, Transaction.TransactionType.TRANSFER_IN, amount, toBalance, fromAccount);
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
    
    private void updateBalance(String accountNumber, double newBalance) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            
            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            pstmt.executeUpdate();
        }
    }
    
    private void recordTransaction(Account account, Transaction.TransactionType type, 
                                 double amount, double balanceAfter, String relatedAccount) 
            throws SQLException {
        Transaction tx = new Transaction(account.getAccountNumber(), type, amount, 
                                       balanceAfter, relatedAccount);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO transactions (account_number, type, amount, balance_after, related_account) " +
                 "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, tx.getAccountNumber());
            pstmt.setString(2, tx.getType().toString());
            pstmt.setDouble(3, tx.getAmount());
            pstmt.setDouble(4, tx.getBalanceAfter());
            pstmt.setString(5, tx.getRelatedAccount());
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    tx.setTxId(rs.getLong(1));
                }
            }
        }
    }
    
    public List<Transaction> getTransactionHistory(String accountNumber) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT * FROM transactions WHERE account_number = ? ORDER BY created_at DESC")) {
            
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Transaction tx = new Transaction(
                    rs.getString("account_number"),
                    Transaction.TransactionType.valueOf(rs.getString("type")),
                    rs.getDouble("amount"),
                    rs.getDouble("balance_after"),
                    rs.getString("related_account")
                );
                tx.setTxId(rs.getLong("tx_id"));
                transactions.add(tx);
            }
        }
        
        return transactions;
    }
    
    private String generateAccountNumber() {
        return String.format("%010d", System.currentTimeMillis() % 10000000000L);
    }
    
    public Account getAccount(String accountNumber) {
        return accountsCache.get(accountNumber);
    }
}