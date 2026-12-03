package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.Patient;
import appointmenttracking.persistence.PatientMapper;

public class PatientList {
    private List<Patient> patients;
    private PatientMapper patientMapper;

    public PatientList(PatientMapper patientMapper) {
        this.patientMapper = patientMapper;
        this.patients = patientMapper.findAll();
    }

    public void addPatient(Patient patient) {
        patientMapper.insert(patient);
        patients.add(patient);
    }

    public Patient findPatient(String insuranceNumber) {
        return patientMapper.findPatient(insuranceNumber);
    }

    public Patient findPatientById(int patientId) {
        return patientMapper.findPatientById(patientId);
    }

    public List<Patient> getPatients() {
        return patients;
    }

}
