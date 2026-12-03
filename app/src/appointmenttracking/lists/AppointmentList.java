package appointmenttracking.lists;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import appointmenttracking.Appointment;
import appointmenttracking.Patient;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;
import appointmenttracking.Resource;
import appointmenttracking.TimeSlot;
import appointmenttracking.persistence.AppointmentMapper;
import appointmenttracking.persistence.TimeSlotMapper;
import appointmenttracking.types.AppointmentStatus;
import appointmenttracking.types.ReferralType;
import appointmenttracking.types.TimeSlotStatus;

public class AppointmentList {
    private List<Appointment> appointments;
    private AppointmentMapper appointmentMapper;
    private TimeSlotMapper timeSlotMapper;

    public AppointmentList(AppointmentMapper appointmentMapper, TimeSlotMapper timeSlotMapper) {
        this.appointmentMapper = appointmentMapper;
        this.timeSlotMapper = timeSlotMapper;
        this.appointments = appointmentMapper.findAll();
    }

    public Appointment createAppointment(Patient patient, HealthcareProfessional hcp, MedicalService service,
            TimeSlot slot) {
        if (slot.getStatus() != TimeSlotStatus.Available) {
            throw new IllegalStateException("Time slot is no longer available.");
        }
        if (slot.getDuration() != service.getDuration()) {
            throw new IllegalArgumentException("slot length (" + slot.getDuration()
                    + " min) does not match the service duration (" + service.getDuration() + " min)");
        }
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.Booked && a.getHcp().equals(hcp)
                    && a.getSlot().overlaps(slot)) {
                throw new IllegalStateException("professional is already booked at that time");
            }
        }
        Appointment appointment = new Appointment(patient, hcp, service, slot); // checks OCL BookedWithin...
        appointmentMapper.insert(appointment);
        slot.setStatus(TimeSlotStatus.Booked);
        timeSlotMapper.update(slot);
        appointments.add(appointment);
        return appointment;
    }

    public Appointment findAppointment(int appointmentId) {
        for (Appointment a : appointments) {
            if (a.getAppointmentId() == appointmentId) {
                return a;
            }
        }
        return null;
    }

    public Appointment findAppointmentByPatient(Patient patient) {
        for (Appointment appt : appointments) {
            if (appt.getPatient() != null && appt.getPatient().equals(patient)) {
                return appt;
            }
        }
        return null;
    }

    // Booked appointments of the professional on or after startDate
    public List<Appointment> findByProfessional(HealthcareProfessional hcp, LocalDate startDate) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (isBookedFrom(a, startDate) && a.getHcp().equals(hcp)) {
                result.add(a);
            }
        }
        return result;
    }

    // Booked appointments of the patient on or after startDate
    public List<Appointment> findByPatient(Patient patient, LocalDate startDate) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (isBookedFrom(a, startDate) && a.getPatient().equals(patient)) {
                result.add(a);
            }
        }
        return result;
    }

    // Booked appointments holding the resource on or after startDate
    public List<Appointment> findByResource(Resource resource, LocalDate startDate) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (isBookedFrom(a, startDate) && a.getResources().contains(resource)) {
                result.add(a);
            }
        }
        return result;
    }

    // Booked appointments whose referral has the given type (no referral = None),
    // on or after startDate
    public List<Appointment> findByReferralType(ReferralType type, LocalDate startDate) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (isBookedFrom(a, startDate) && referralTypeOf(a) == type) {
                result.add(a);
            }
        }
        return result;
    }

    // Cancels the appointment and returns the freed slot
    public TimeSlot cancelAppointment(int appointmentId) {
        Appointment a = findAppointment(appointmentId);
        if (a == null) {
            throw new IllegalArgumentException("appointment not found");
        }
        a.cancel();
        appointmentMapper.update(a);
        timeSlotMapper.update(a.getSlot());
        return a.getSlot();
    }

    public void updateAppointment(Appointment a) {
        appointmentMapper.update(a);
    }

    // an appointment booked without a referral counts as ReferralType.None
    private ReferralType referralTypeOf(Appointment a) {
        return a.getReferral() == null ? ReferralType.None : a.getReferral().getReferralType();
    }

    // startDate null = today
    private boolean isBookedFrom(Appointment a, LocalDate startDate) {
        LocalDate from = startDate == null ? LocalDate.now() : startDate;
        return a.getStatus() == AppointmentStatus.Booked && !a.getSlot().getDate().isBefore(from);
    }
}