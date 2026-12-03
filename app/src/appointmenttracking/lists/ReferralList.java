package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.Referral;
import appointmenttracking.Patient;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;
import appointmenttracking.types.ReferralStatus;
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

    public List<Referral> getReferrals() {
        return referrals;
    }

    public Referral findReferral(Patient patient, HealthcareProfessional hcp, MedicalService service) {
        for (Referral r : referrals) {
            if (!r.getPatient().equals(patient) || r.getStatus() == ReferralStatus.Denied) {
                continue;
            }
            if (r.getRequestedProfessional() != null) {
                if (r.getRequestedProfessional().equals(hcp)) {
                    return r;
                }
            } else if (r.getRequestedSpecialty() != null && hcp.getSpecialty() != null
                    && r.getRequestedSpecialty().sameAs(hcp.getSpecialty())) {
                return r;
            }
        }
        return null;
    }
}
