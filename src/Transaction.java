public class Transaction {
    public enum TransactionType {
        DEPOSIT, WITHDRAW, TRANSFER_IN, TRANSFER_OUT
    }

    private long txId;
    private String accountNumber;
    private TransactionType type;
    private double amount;
    private double balanceAfter;
    private String relatedAccount;
    private java.sql.Timestamp createdAt;

    public Transaction(String accountNumber, TransactionType type, double amount, 
                      double balanceAfter, String relatedAccount) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.relatedAccount = relatedAccount;
        this.createdAt = new java.sql.Timestamp(System.currentTimeMillis());
    }

    // Getters
    public long getTxId() { return txId; }
    public String getAccountNumber() { return accountNumber; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getRelatedAccount() { return relatedAccount; }
    public java.sql.Timestamp getCreatedAt() { return createdAt; }

    public void setTxId(long txId) {
        this.txId = txId;
    }

    @Override
    public String toString() {
        return String.format("Transaction [type=%s, account=%s, amount=%.2f, balanceAfter=%.2f, related=%s, time=%s]",
                type, accountNumber, amount, balanceAfter, relatedAccount, createdAt);
    }
}