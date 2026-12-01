public class BankStaff {

    private String staffId;
    private String fullName;
    private String phoneNumber;

    // Constructor
    public BankStaff(String staffId, String fullName,
                     String phoneNumber) {

        this.staffId = staffId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }

    // Getters
    public String getStaffId() {
        return staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
