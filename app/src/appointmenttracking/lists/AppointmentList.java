package appointmenttracking.lists;

import java.util.ArrayList;
import java.util.List;

import appointmenttracking.Appointment;
import appointmenttracking.Patient;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.MedicalService;
import appointmenttracking.TimeSlot;
import appointmenttracking.types.TimeslotStatus;
import java.time.LocalDate;
import appointmenttracking.types.AppointmentStatus;
import appointmenttracking.Referral;
import appointmenttracking.types.ReferralType;

public class AppointmentList {
	
    private List<Appointment> appointments = new ArrayList<>();

    public Appointment createAppointment(Patient patient, HealthcareProfessional hcp, MedicalService service,
            TimeSlot slot) {
        Appointment appointment = new Appointment(patient, hcp, service, slot);
        slot.setStatus(TimeslotStatus.Booked);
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
    
    public List<Appointment> findByProfessional(HealthcareProfessional hcp, LocalDate startDate) {
    	
    	List<Appointment> result = new ArrayList<>();

        if (startDate == null) {
            startDate = LocalDate.now();
        }

        for (Appointment appt : appointments) {
            if (appt.getHcp() == hcp && appt.getStatus() != AppointmentStatus.Cancelled
                    && !appt.getSlot().getDate().isBefore(startDate)) {
            	result.add(appt);
            }
        }
        return result;
    }
    
    public List<Appointment> findByPatient(Patient patient, LocalDate startDate) {

        List<Appointment> result = new ArrayList<>();

        if (startDate == null) {
            startDate = LocalDate.now();
        }

        for (Appointment appt : appointments) {
            if (appt.getPatient() == patient && appt.getStatus() != AppointmentStatus.Cancelled
                    && !appt.getSlot().getDate().isBefore(startDate)) {

                result.add(appt);
            }
        }
        return result;
    }
    
    public List<Appointment> findByReferralType(ReferralType type, LocalDate startDate, ReferralList referralList) {

        List<Appointment> result = new ArrayList<>();

        if (startDate == null) {
            startDate = LocalDate.now();
        }

        for (Appointment appt : appointments) {

            if (appt.getStatus() == AppointmentStatus.Cancelled || appt.getSlot().getDate().isBefore(startDate)) {
                continue;
            }

            Referral referral = referralList.findReferral(appt.getPatient(), appt.getHcp(), appt.getService());

            if (referral != null && referral.getReferralType() == type) {
                result.add(appt);
            } else if (referral == null && type == ReferralType.None) {
                result.add(appt);
            }
        }

        return result;
    }
}