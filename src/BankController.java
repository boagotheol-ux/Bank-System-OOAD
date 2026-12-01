
import java.util.ArrayList;

public class BankController {

    private ArrayList<Customer> customers;
    private ArrayList<Account> accounts;
    private TransactionServices transactionService;

    // Constructor
    public BankController() {
        customers = new ArrayList<>();
        accounts = new ArrayList<>();
        transactionService = new TransactionServices();
    }

    // REGISTER CUSTOMER
    public void registerCustomer(Customer customer) {

        if (customer != null &&
                findCustomer(customer.getCustomerId()) == null) {

            customers.add(customer);
            System.out.println("Customer registered successfully!");
        }
    }

    // FIND CUSTOMER
    public Customer findCustomer(int customerId) {

        for (Customer customer : customers) {

            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }

        return null;
    }

    // GET ALL CUSTOMERS
    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    // OPEN ACCOUNT
    public boolean openAccount(Customer customer, Account account) {

        if (customer == null || account == null) {
            return false;
        }

        if (findCustomer(customer.getCustomerId()) == null) {
            return false;
        }

        if (findAccount(account.getAccountNumber()) != null) {
            return false;
        }

        customer.addAccount(account);
        accounts.add(account);

        return true;
    }

    // FIND ACCOUNT
    public Account findAccount(String accountNumber) {

        if (accountNumber == null) {
            return null;
        }

        for (Account account : accounts) {

            if (account.getAccountNumber().equalsIgnoreCase(
                    accountNumber.trim())) {

                return account;
            }
        }

        return null;
    }

    // GET ALL ACCOUNTS
    public ArrayList<Account> getAccounts() {
        return accounts;
    }

    // DEPOSIT MONEY
    public boolean depositMoney(Account account, double amount) {

        return transactionService.deposit(account, amount);
    }

    // WITHDRAW MONEY
    public boolean withdrawMoney(Account account, double amount) {

        return transactionService.withdraw(account, amount);
    }

    // APPLY MONTHLY INTEREST
    public void applyMonthlyInterest() {

        for (Account account : accounts) {
            account.addMonthlyInterest();
        }
    }

    // DISPLAY CUSTOMERS
    public void displayCustomers() {

        for (Customer customer : customers) {

            System.out.println("Customer ID: " + customer.getCustomerId());
            System.out.println("Customer Name: " + customer.getFullName());
            System.out.println("Phone: " + customer.getPhoneNumber());
            System.out.println("Email: " + customer.getEmail());

            System.out.println("-------------------------");
        }
    }
}
