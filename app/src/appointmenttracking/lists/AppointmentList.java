package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.Appointment;
import appointmenttracking.Patient;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;
import appointmenttracking.TimeSlot;
import appointmenttracking.persistence.AppointmentMapper;
import appointmenttracking.persistence.TimeSlotMapper;
import appointmenttracking.types.TimeslotStatus;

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
        Appointment appointment = new Appointment(patient, hcp, service, slot);
        appointmentMapper.insert(appointment);
        slot.setStatus(TimeslotStatus.Booked);
        timeSlotMapper.update(slot);
        appointments.add(appointment);
        return appointment;
    }

    public Appointment findAppointmentByPatient(Patient patient) {
        for (Appointment appt : appointments) {
            if (appt.getPatient() != null && appt.getPatient().equals(patient)) {
                return appt;
            }
        }
        return null;
    }
}
