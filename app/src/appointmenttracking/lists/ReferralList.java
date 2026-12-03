package appointmenttracking.lists;

import java.util.ArrayList;
import java.util.List;

import appointmenttracking.Referral;
import appointmenttracking.Patient;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;

public class ReferralList {
    private List<Referral> referrals = new ArrayList<>();

    public void addReferral(Referral referral) {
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