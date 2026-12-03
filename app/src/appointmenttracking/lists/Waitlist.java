package appointmenttracking.lists;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import appointmenttracking.AppointmentOffer;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;
import appointmenttracking.Patient;
import appointmenttracking.Specialty;
import appointmenttracking.TimeSlot;
import appointmenttracking.WaitlistEntry;
import appointmenttracking.persistence.WaitlistEntryMapper;
import appointmenttracking.types.Priority;
import appointmenttracking.types.ReferralType;
import appointmenttracking.types.WaitlistStatus;

public class Waitlist {
    private List<WaitlistEntry> entries;
    private WaitlistEntryMapper waitlistEntryMapper;

    public Waitlist(WaitlistEntryMapper waitlistEntryMapper) {
        this.waitlistEntryMapper = waitlistEntryMapper;
        this.entries = waitlistEntryMapper.findAll();
    }

    public WaitlistEntry createEntry(Patient patient, MedicalService service, LocalDate preferredStartDate,
            LocalDate preferredEndDate, ReferralType referralType, String description,
            HealthcareProfessional hcp, Specialty specialty) {
        WaitlistEntry entry = new WaitlistEntry(patient, service, hcp, specialty, preferredStartDate,
                preferredEndDate, referralType, description);
        waitlistEntryMapper.insert(entry);
        entries.add(entry);
        return entry;
    }

    public WaitlistEntry findEntry(int entryId) {
        for (WaitlistEntry e : entries) {
            if (e.getEntryId() == entryId) {
                return e;
            }
        }
        return null;
    }

    public AppointmentOffer findOffer(int offerId) {
        for (WaitlistEntry e : entries) {
            for (AppointmentOffer o : e.getOffers()) {
                if (o.getOfferId() == offerId) {
                    return o;
                }
            }
        }
        return null;
    }

    public List<WaitlistEntry> findEligible(TimeSlot slot) {
        List<WaitlistEntry> eligible = new ArrayList<>();
        for (WaitlistEntry e : entries) {
            if (e.matches(slot)) {
                eligible.add(e);
            }
        }
        eligible.sort(Comparator.<WaitlistEntry>comparingInt(e -> e.getPriority() == Priority.Urgent ? 0 : 1)
                .thenComparing(WaitlistEntry::getDateAdded)
                .thenComparingInt(WaitlistEntry::getEntryId));
        return eligible;
    }

    public void removeEntry(WaitlistEntry entry) {
        if (entry.getStatus() != WaitlistStatus.Waiting) {
            throw new IllegalStateException("only a waiting entry can be removed");
        }
        entry.setStatus(WaitlistStatus.Removed);
        waitlistEntryMapper.update(entry);
    }

    // saves a changed priority, status or a new offer (offers are saved with their entry)
    public void updateEntry(WaitlistEntry entry) {
        waitlistEntryMapper.update(entry);
    }

    public List<WaitlistEntry> getEntries() {
        return entries;
    }
}
