package appointmenttracking;

import appointmenttracking.types.ReferralPriority;
import appointmenttracking.types.ReferralStatus;
import appointmenttracking.types.ReferralType;

public class Referral {
    private int referralId;
    private String clinicalReason;
    private ReferralPriority priority;
    private ReferralStatus status;
    private ReferralType referralType;
    private Patient patient;
    private HealthcareProfessional hcp;
    private MedicalService service;

    public Referral(int referralId, String clinicalReason, ReferralPriority priority,
            ReferralStatus status, ReferralType referralType, Patient patient, HealthcareProfessional hcp, MedicalService service) {
        this.referralId = referralId;
        this.clinicalReason = clinicalReason;
        this.priority = priority;
        this.status = status;
        this.referralType = referralType;
        this.patient = patient;
        this.hcp = hcp;
        this.service = service;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthcareProfessional getHcp() {
        return hcp;
    }

    public MedicalService getService() {
        return service;
    }
    
    public ReferralType getReferralType() {
        return referralType;
    }
}