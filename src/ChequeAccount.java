
public class ChequeAccount extends Account {

    // Employment information
    private String companyName;
    private String companyAddress;

    // Constructor
    public ChequeAccount(String accountNumber, double balance,
                         String branch, String companyName,
                         String companyAddress, boolean employed) {

        super(accountNumber, balance, branch);

        // Check employment status
        if (!employed) {
            throw new IllegalArgumentException(
                    "Customer must be employed"
            );
        }

        // Check company details
        if (companyName == null || companyName.trim().isEmpty()
                || companyAddress == null
                || companyAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Company name and address are required"
            );
        }

        this.companyName = companyName;
        this.companyAddress = companyAddress;
    }

    // Withdraw money
    @Override
    public boolean withdraw(double amount) {

        if (amount > 0 && amount <= getBalance()) {
            setBalance(getBalance() - amount);
            return true;
        }

        return false;
    }

    // Cheque account has no monthly interest
    @Override
    public double calculateMonthlyInterest() {
        return 0.0;
    }

    // Get company name
    public String getCompanyName() {
        return companyName;
    }

    // Get company address
    public String getCompanyAddress() {
        return companyAddress;
    }
}
