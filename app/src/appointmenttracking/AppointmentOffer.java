package appointmenttracking;

import java.time.LocalDate;

import appointmenttracking.types.OfferStatus;

public class AppointmentOffer {
    private static int nextId = 1;

    private int offerId;
    private LocalDate offerDate;
    private OfferStatus status;
    private WaitlistEntry entry;
    private TimeSlot slot;
    private Appointment appointment;

    public AppointmentOffer(WaitlistEntry entry, TimeSlot slot) {
        this.offerId = nextId++;
        this.offerDate = LocalDate.now();
        this.status = OfferStatus.Pending;
        this.entry = entry;
        this.slot = slot;
    }

    public int getOfferId() {
        return offerId;
    }

    public LocalDate getOfferDate() {
        return offerDate;
    }

    public OfferStatus getStatus() {
        return status;
    }

    public void setStatus(OfferStatus status) {
        this.status = status;
    }

    public WaitlistEntry getEntry() {
        return entry;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }
}
