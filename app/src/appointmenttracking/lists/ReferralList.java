package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.Referral;
import appointmenttracking.Patient;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;
import appointmenttracking.persistence.ReferralMapper;

public class ReferralList {
    private List<Referral> referrals;
    private ReferralMapper referralMapper;

    public ReferralList(ReferralMapper referralMapper) {
        this.referralMapper = referralMapper;
        this.referrals = referralMapper.findAll();
    }

    public void addReferral(Referral referral) {
        referralMapper.insert(referral);
        referrals.add(referral);
    }

    // the referral names the requested professional or specialty, not the service (Data Model)
    public Referral findReferral(Patient patient, HealthcareProfessional hcp, MedicalService service) {
        for (Referral r : referrals) {
            if (r.getPatient().equals(patient) && (hcp.equals(r.getRequestedProfessional())
                    || (r.getRequestedSpecialty() != null
                            && r.getRequestedSpecialty().getName().equalsIgnoreCase(hcp.getSpecialty().getName())))) {
                return r;
            }
        }
        return null;
    }
}
