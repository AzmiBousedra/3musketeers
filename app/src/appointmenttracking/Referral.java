package appointmenttracking;

import appointmenttracking.types.Priority;
import appointmenttracking.types.ReferralStatus;
import appointmenttracking.types.ReferralType;

public class Referral {
    private static int nextId = 1;

    private int referralId;
    private String clinicalReason;
    private Priority priority;
    private ReferralStatus status;
    private ReferralType type;
    private Patient patient;
    private HealthcareProfessional referringProfessional;
    private HealthcareProfessional requestedProfessional;
    private Specialty requestedSpecialty;

    public Referral(String clinicalReason, Priority priority, ReferralStatus status, ReferralType type,
            Patient patient, HealthcareProfessional referringProfessional,
            HealthcareProfessional requestedProfessional, Specialty requestedSpecialty) {
        if (referringProfessional == null) {
            throw new IllegalArgumentException("a referral needs a referring professional");
        }
        if (requestedProfessional == null && requestedSpecialty == null) {
            throw new IllegalArgumentException("a referral needs a requested specialty or professional");
        }
        if (patient == null) {
            throw new IllegalArgumentException("a referral needs a patient");
        }
        this.referralId = nextId++;
        this.clinicalReason = clinicalReason;
        this.priority = priority;
        this.status = status;
        this.type = type;
        this.patient = patient;
        this.referringProfessional = referringProfessional;
        this.requestedProfessional = requestedProfessional;
        this.requestedSpecialty = requestedSpecialty;
    }

    public int getReferralId() {
        return referralId;
    }

    public String getClinicalReason() {
        return clinicalReason;
    }

    public Priority getPriority() {
        return priority;
    }

    public ReferralStatus getStatus() {
        return status;
    }

    public void setStatus(ReferralStatus status) {
        this.status = status;
    }

    public ReferralType getReferralType() {
        return type;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthcareProfessional getReferringProfessional() {
        return referringProfessional;
    }

    public HealthcareProfessional getRequestedProfessional() {
        return requestedProfessional;
    }

    public Specialty getRequestedSpecialty() {
        return requestedSpecialty;
    }
}