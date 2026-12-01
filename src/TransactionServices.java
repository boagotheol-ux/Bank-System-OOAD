
import Database.TransactionDAO;

public class TransactionServices {

    // Database connection through DAO
    private TransactionDAO transactionDAO;

    // Constructor
    public TransactionServices() {
        transactionDAO = new TransactionDAO();
    }

    // Process deposit
    public boolean deposit(Account account, double amount) {

        if (account == null || amount <= 0) {
            System.out.println("Invalid deposit details.");
            return false;
        }

        if (account.deposit(amount)) {

            transactionDAO.addTransaction(
                    account.getAccountNumber(),
                    "DEPOSIT",
                    amount
            );

            System.out.println("Deposit completed successfully!");
            return true;
        }

        System.out.println("Deposit failed.");
        return false;
    }

    // Process withdrawal
    public boolean withdraw(Account account, double amount) {

        if (account == null || amount <= 0) {
            System.out.println("Invalid withdrawal details.");
            return false;
        }

        if (account.withdraw(amount)) {

            transactionDAO.addTransaction(
                    account.getAccountNumber(),
                    "WITHDRAWAL",
                    amount
            );

            System.out.println("Withdrawal completed successfully!");
            return true;
        }

        System.out.println("Withdrawal failed. Check your balance or account rules.");
        return false;
    }

    // Check account balance
    public double checkBalance(Account account) {

        if (account == null) {
            return 0.0;
        }

        return account.getBalance();
    }
}

