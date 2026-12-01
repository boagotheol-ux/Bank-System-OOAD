
public abstract class Account implements AccountOperations {

    // Attributes
    private String accountNumber;
    private double balance;
    private String branch;

    // Constructor
    public Account(String accountNumber, double balance, String branch) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.branch = branch;
    }

    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getBranch() {
        return branch;
    }

    // Deposit money
    @Override
    public boolean deposit(double amount) {
        if (amount > 0) {
            balance = balance + amount;
            return true;
        }
        return false;
    }

    // Overloaded deposit method
    public boolean deposit(double amount, String description) {
        if (deposit(amount)) {
            System.out.println("Deposit successful: " + description);
            return true;
        }
        return false;
    }

    // Allow child classes to update balance
    protected void setBalance(double balance) {
        this.balance = balance;
    }

    // Abstract methods
    @Override
    public abstract boolean withdraw(double amount);

    public abstract double calculateMonthlyInterest();

    // Add monthly interest
    public void addMonthlyInterest() {
        balance = balance + calculateMonthlyInterest();
    }
}
