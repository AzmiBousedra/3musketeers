package appointmenttracking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import appointmenttracking.types.OfferStatus;
import appointmenttracking.types.Priority;
import appointmenttracking.types.ReferralType;
import appointmenttracking.types.TimeSlotStatus;
import appointmenttracking.types.WaitlistStatus;

public class WaitlistEntry {
    private static int nextId = 1; // Could be implemented better

    private int entryId;
    private Patient patient;
    private MedicalService service;
    private HealthcareProfessional preferredProfessional; // 0..1
    private Specialty preferredSpecialty; // 0..1
    private LocalDate preferredStartDate; // both or neither
    private LocalDate preferredEndDate;
    private ReferralType referralType; // nullable
    private String description;
    private Priority priority = Priority.Normal;
    private LocalDate dateAdded;
    private WaitlistStatus status = WaitlistStatus.Waiting;
    private List<AppointmentOffer> offers = new ArrayList<>();

    public WaitlistEntry(Patient patient, MedicalService service, HealthcareProfessional preferredProfessional,
            Specialty preferredSpecialty, LocalDate preferredStartDate, LocalDate preferredEndDate,
            ReferralType referralType, String description) {
        if (patient == null || service == null) {
            throw new IllegalArgumentException("patient and service are required");
        }
        if ((preferredStartDate == null) != (preferredEndDate == null)) {
            throw new IllegalArgumentException("give both a start and an end date, or neither");
        }
        if (preferredStartDate != null && preferredStartDate.isAfter(preferredEndDate)) {
            throw new IllegalArgumentException("start date is after end date");
        }
        if (preferredProfessional == null && preferredSpecialty == null && preferredStartDate == null) {
            throw new IllegalArgumentException("must specify professional, specialty, or date range");
        }
        this.entryId = nextId++;
        this.patient = patient;
        this.service = service;
        this.preferredProfessional = preferredProfessional;
        this.preferredSpecialty = preferredSpecialty;
        this.preferredStartDate = preferredStartDate;
        this.preferredEndDate = preferredEndDate;
        this.referralType = referralType;
        this.description = description;
        this.dateAdded = LocalDate.now();
    }

    // Does a freed slot satisfy this entry?
    public boolean matches(TimeSlot slot) {
        if (status != WaitlistStatus.Waiting || slot.getStatus() != TimeSlotStatus.Available) {
            return false;
        }
        if (slot.getDuration() != service.getDuration()) {
            return false;
        }
        if (preferredStartDate != null && (slot.getDate().isBefore(preferredStartDate)
                || slot.getDate().isAfter(preferredEndDate))) {
            return false;
        }
        HealthcareProfessional slotProfessional = slot.getProfessional();
        if (slotProfessional == null) {
            return false;
        }
        if (preferredProfessional != null && !preferredProfessional.equals(slotProfessional)) {
            return false;
        }
        if (preferredSpecialty != null && !preferredSpecialty.sameAs(slotProfessional.getSpecialty())) {
            return false;
        }
        return true;
    }

    public AppointmentOffer createOffer(TimeSlot slot) {
        if (!matches(slot)) {
            throw new IllegalArgumentException("slot does not match the waitlist entry");
        }
        for (AppointmentOffer o : offers) {
            if (o.getStatus() == OfferStatus.Pending) {
                throw new IllegalStateException("entry already has a pending offer");
            }
        }
        AppointmentOffer offer = new AppointmentOffer(this, slot);
        offers.add(offer);
        return offer;
    }

    // used by WaitlistEntryMapper when loading a stored entry and its offers
    public void setEntryId(int entryId) {
        this.entryId = entryId;
        nextId = Math.max(nextId, entryId + 1);
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public void addOffer(AppointmentOffer offer) {
        offers.add(offer);
    }

    public int getEntryId() {
        return entryId;
    }

    public Patient getPatient() {
        return patient;
    }

    public MedicalService getService() {
        return service;
    }

    public HealthcareProfessional getPreferredProfessional() {
        return preferredProfessional;
    }

    public Specialty getPreferredSpecialty() {
        return preferredSpecialty;
    }

    public LocalDate getPreferredStartDate() {
        return preferredStartDate;
    }

    public LocalDate getPreferredEndDate() {
        return preferredEndDate;
    }

    public ReferralType getReferralType() {
        return referralType;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public WaitlistStatus getStatus() {
        return status;
    }

    public void setStatus(WaitlistStatus status) {
        this.status = status;
    }

    public List<AppointmentOffer> getOffers() {
        return Collections.unmodifiableList(offers);
    }
}
