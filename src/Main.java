import java.util.List;
import java.util.Scanner;

public class Main {
    private static BankService bankService;
    private static Scanner scanner;

    public static void main(String[] args) {
        try {
            bankService = new BankService();
            scanner = new Scanner(System.in);
            
            while (true) {
                showMenu();
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                
                switch (choice) {
                    case 1:
                        createAccount();
                        break;
                    case 2:
                        deposit();
                        break;
                    case 3:
                        withdraw();
                        break;
                    case 4:
                        transfer();
                        break;
                    case 5:
                        checkBalance();
                        break;
                    case 6:
                        showTransactionHistory();
                        break;
                    case 7:
                        System.out.println("Thank you for using our banking system!");
                        DatabaseConnection.closeConnection();
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (Exception e) {
            System.out.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void showMenu() {
        System.out.println("\n=== Bank Management System ===");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. Check Balance");
        System.out.println("6. Transaction History");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }
    
    private static void createAccount() {
        try {
            System.out.print("Enter account holder name: ");
            String name = scanner.nextLine();
            
            System.out.print("Enter initial deposit amount: ");
            double amount = scanner.nextDouble();
            
            Account account = bankService.createAccount(name, amount);
            System.out.println("Account created successfully!");
            System.out.println("Account Number: " + account.getAccountNumber());
            
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
    }
    
    private static void deposit() {
        try {
            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine();
            
            System.out.print("Enter deposit amount: ");
            double amount = scanner.nextDouble();
            
            bankService.deposit(accountNumber, amount);
            System.out.println("Deposit successful!");
            
            Account account = bankService.getAccount(accountNumber);
            System.out.printf("New balance: $%.2f%n", account.getBalance());
            
        } catch (Exception e) {
            System.out.println("Error during deposit: " + e.getMessage());
        }
    }
    
    private static void withdraw() {
        try {
            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine();
            
            System.out.print("Enter withdrawal amount: ");
            double amount = scanner.nextDouble();
            
            bankService.withdraw(accountNumber, amount);
            System.out.println("Withdrawal successful!");
            
            Account account = bankService.getAccount(accountNumber);
            System.out.printf("New balance: $%.2f%n", account.getBalance());
            
        } catch (Exception e) {
            System.out.println("Error during withdrawal: " + e.getMessage());
        }
    }
    
    private static void transfer() {
        try {
            System.out.print("Enter source account number: ");
            String fromAccount = scanner.nextLine();
            
            System.out.print("Enter destination account number: ");
            String toAccount = scanner.nextLine();
            
            System.out.print("Enter transfer amount: ");
            double amount = scanner.nextDouble();
            
            bankService.transfer(fromAccount, toAccount, amount);
            System.out.println("Transfer successful!");
            
            Account account = bankService.getAccount(fromAccount);
            System.out.printf("New balance in source account: $%.2f%n", account.getBalance());
            
        } catch (Exception e) {
            System.out.println("Error during transfer: " + e.getMessage());
        }
    }
    
    private static void checkBalance() {
        try {
            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine();
            
            Account account = bankService.getAccount(accountNumber);
            if (account != null) {
                System.out.println("\nAccount Details:");
                System.out.println("Holder: " + account.getHolderName());
                System.out.printf("Balance: $%.2f%n", account.getBalance());
            } else {
                System.out.println("Account not found!");
            }
        } catch (Exception e) {
            System.out.println("Error checking balance: " + e.getMessage());
        }
    }
    
    private static void showTransactionHistory() {
        try {
            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine();
            
            List<Transaction> transactions = bankService.getTransactionHistory(accountNumber);
            
            if (transactions.isEmpty()) {
                System.out.println("No transactions found for this account.");
                return;
            }
            
            System.out.println("\nTransaction History:");
            System.out.println("----------------------------------------");
            for (Transaction tx : transactions) {
                System.out.println(tx);
            }
            System.out.println("----------------------------------------");
            
        } catch (Exception e) {
            System.out.println("Error retrieving transaction history: " + e.getMessage());
        }
    }
}