public class Account {
    private String accountNumber;
    private String holderName;
    private double balance;
    private java.sql.Timestamp createdAt;

    public Account(String accountNumber, String holderName, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
        this.createdAt = new java.sql.Timestamp(System.currentTimeMillis());
    }

    // Getters and setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public java.sql.Timestamp getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Account [accountNumber=" + accountNumber + ", holderName=" + holderName + 
               ", balance=" + balance + ", createdAt=" + createdAt + "]";
    }
}