
public class Company extends Customer {

    private String companyName;
    private String companyAddress;

    // Constructor
    public Company(int customerId,
                   String fullName,
                   String phoneNumber,
                   String email,
                   String companyName,
                   String companyAddress) {

        super(customerId, fullName, phoneNumber, email);

        this.companyName = companyName;
        this.companyAddress = companyAddress;
    }

    // Getters
    public String getCompanyName() {
        return companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    // Setters
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }
}
