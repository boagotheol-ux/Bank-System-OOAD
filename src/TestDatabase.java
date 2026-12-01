import Database.AccountDAO;

public class TestDatabase {

    public static void main(String[] args) {

        AccountDAO accountDAO = new AccountDAO();

        Account account = new SavingAccount(
                "ACC002", 1000.00, "Gaborone"
        );

        accountDAO.addAccount(
                account.getAccountNumber(),
                1,
                "Savings",
                account.getBalance(),
                account.getBranch()
        );

        TransactionServices service = new TransactionServices();

        service.deposit(account, 500);

        System.out.println("Final balance: " + service.checkBalance(account));
    }
}