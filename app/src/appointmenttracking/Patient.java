package appointmenttracking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    public String getInsuranceNumber() {
        return insuranceNumber;
    }

    public String getRamqNumber() {
        return ramqNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getInsuranceProvider() {
        return insuranceProvider;
    }

}
