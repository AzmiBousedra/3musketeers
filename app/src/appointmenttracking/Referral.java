package appointmenttracking;

import appointmenttracking.types.ReferralPriority;
import appointmenttracking.types.ReferralStatus;
import appointmenttracking.types.ReferralType;

public class Referral {
    private int referralId;
    private String clinicalReason;
    private ReferralPriority priority;
    private ReferralStatus status;
    private ReferralType type;
    private Patient patient;
    private HealthcareProfessional referringProfessional;
    private HealthcareProfessional requestedProfessional; // 0..1
    private Specialty requestedSpecialty; // 0..1

    public Referral(int referralId, String clinicalReason, ReferralPriority priority, ReferralStatus status,
            ReferralType type, Patient patient, HealthcareProfessional referringProfessional,
            HealthcareProfessional requestedProfessional, Specialty requestedSpecialty) {
        this.referralId = referralId;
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

    public ReferralPriority getPriority() {
        return priority;
    }

    public ReferralStatus getStatus() {
        return status;
    }

    public ReferralType getType() {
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
