package appointmenttracking;

import java.time.LocalDate;

public class Patient extends User {
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String ramqNumber;
    private String insuranceProvider;
    private String insuranceNumber;

    public Patient(String password, String firstName, String lastName, LocalDate dateOfBirth,
            String phoneNumber, String ramqNumber, String insuranceProvider,
            String insuranceNumber) {
        super(password, firstName, lastName);
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.ramqNumber = ramqNumber;
        this.insuranceProvider = insuranceProvider;
        this.insuranceNumber = insuranceNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getRamqNumber() {
        return ramqNumber;
    }

    public String getInsuranceProvider() {
        return insuranceProvider;
    }

    public String getInsuranceNumber() {
        return insuranceNumber;
    }

}
