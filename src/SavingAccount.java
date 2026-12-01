
public class SavingAccount extends Account {

    // Constructor
    public SavingAccount(String accountNumber, double balance, String branch) {
        super(accountNumber, balance, branch);
    }

    // Savings accounts do not allow withdrawals
    @Override
    public boolean withdraw(double amount) {
        return false;
    }

    // Calculate monthly interest (0.05%)
    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * 0.0005;
    }
}

