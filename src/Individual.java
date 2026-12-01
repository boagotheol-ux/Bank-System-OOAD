
public class Individual extends Customer {

    private String nationalId;

    public Individual(int customerId,
                      String fullName,
                      String phoneNumber,
                      String email,
                      String nationalId) {

        super(customerId, fullName, phoneNumber, email);

        this.nationalId = nationalId;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }
}


