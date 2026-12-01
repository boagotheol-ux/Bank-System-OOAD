public class Verification {

    private String verificationId;
    private String customerId;
    private boolean verified;

    // Constructor
    public Verification(String verificationId, String customerId) {

        this.verificationId = verificationId;
        this.customerId = customerId;
        this.verified = false;
    }

    // Verify customer
    public void verifyCustomer() {
        verified = true;
    }

    // Check verification status
    public boolean isVerified() {
        return verified;
    }

    // Getters
    public String getVerificationId() {
        return verificationId;
    }

    public String getCustomerId() {
        return customerId;
    }
}