package appointmenttracking;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import appointmenttracking.types.AppointmentStatus;
import appointmenttracking.types.TimeSlotStatus;

public class Appointment {
    private static int nextId = 1; // Could be implemented better

    private int appointmentId;
    private AppointmentStatus status;
    private LocalTime arrivalTime;
    private String additionalNotes;
    private Patient patient;
    private HealthcareProfessional hcp;
    private MedicalService service;
    private TimeSlot slot;
    private Referral referral;
    private AdministrativeStaff bookedBy;
    private List<Resource> resources = new ArrayList<>();

    public Appointment(Patient patient, HealthcareProfessional hcp, MedicalService service, TimeSlot slot) {
        if (!hcp.getAvailability().getTimeSlots().contains(slot)) {
            throw new IllegalArgumentException("time slot is not within the professional's availability");
        }
        this.appointmentId = nextId++;
        this.patient = patient;
        this.hcp = hcp;
        this.service = service;
        this.slot = slot;
        this.status = AppointmentStatus.Booked;
    }

    public void cancel() {
        if (status != AppointmentStatus.Booked) {
            throw new IllegalStateException("only a booked appointment can be canceled");
        }
        status = AppointmentStatus.Canceled;
        slot.setStatus(TimeSlotStatus.Available);
    }

    public void allocateResource(Resource resource) {
        if (status != AppointmentStatus.Booked) {
            throw new IllegalStateException("appointment is not booked");
        }
        if (!service.requires(resource)) {
            throw new IllegalArgumentException("resource does not match service requirement");
        }
        if (resources.contains(resource)) {
            throw new IllegalStateException("resource already allocated");
        }
        if (!resource.isAvailableFor(slot)) {
            throw new IllegalStateException("resource unavailable");
        }
        resources.add(resource);
        resource.addAppointment(this);
    }

    // used by AppointmentMapper when loading a stored appointment
    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
        nextId = Math.max(nextId, appointmentId + 1);
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

    public void setReferral(Referral referral) {
        this.referral = referral;
    }

    public void setBookedBy(AdministrativeStaff bookedBy) {
        this.bookedBy = bookedBy;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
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

    public TimeSlot getSlot() {
        return slot;
    }

    public Referral getReferral() {
        return referral;
    }

    public AdministrativeStaff getBookedBy() {
        return bookedBy;
    }

    public List<Resource> getResources() {
        return Collections.unmodifiableList(resources);
    }

    @Override
    public String toString() {
        return "#" + appointmentId + " " + patient.getFirstName() + " " + patient.getLastName()
                + " with " + hcp.getFullName() + ", " + service.getName() + ", "
                + slot.getDate() + " " + slot.getStartTime() + "-" + slot.getEndTime() + " (" + status + ")";
    }
}