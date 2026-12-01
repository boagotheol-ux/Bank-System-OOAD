import java.util.ArrayList;

public class Customer {

    // Attributes
    private int customerId;
    private String fullName;
    private String phoneNumber;
    private String email;

    private ArrayList<Account> accounts;

    // Constructor
    public Customer(int customerId, String fullName,
                    String phoneNumber, String email) {

        this.customerId = customerId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;

        accounts = new ArrayList<>();
    }

    // Get customer ID
    public int getCustomerId() {
        return customerId;
    }

    // Get full name
    public String getFullName() {
        return fullName;
    }

    // Get phone number
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Get email
    public String getEmail() {
        return email;
    }

    // Add an account
    public void addAccount(Account account) {
        if (account != null) {
            accounts.add(account);
        }
    }

    // Get all customer accounts
    public ArrayList<Account> getAccounts() {
        return accounts;
    }
}