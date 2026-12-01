public class Login {

    private String username;
    private String password;

    // Constructor
    public Login(String username, String password) {

        this.username = username;
        this.password = password;
    }

    // Check login details
    public boolean authenticate(String enteredUsername,
                                String enteredPassword) {

        return username.equals(enteredUsername)
                && password.equals(enteredPassword);
    }
}