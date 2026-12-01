public class InvestmentAccount extends Account {

    // Constructor
    public InvestmentAccount(String accountNumber, double balance, String branch) {
        super(accountNumber, balance, branch);

        // Minimum opening deposit is BWP500
        if (balance < 500) {
            throw new IllegalArgumentException(
                    "Minimum investment deposit is BWP500"
            );
        }
    }

    // Allow withdrawals
    @Override
    public boolean withdraw(double amount) {

        if (amount > 0 && amount <= getBalance()) {
            setBalance(getBalance() - amount);
            return true;
        }

        return false;
    }

    // Calculate 5% monthly interest
    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * 0.05;
    }
}
