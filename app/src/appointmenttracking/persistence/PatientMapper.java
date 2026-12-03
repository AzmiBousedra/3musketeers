package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import appointmenttracking.Patient;

public class PatientMapper extends AbstractMapper<Patient> {

	public PatientMapper(DatabaseConnection db) {
		super(db);
	}

	// a patient is identified by RAMQ or private insurance number (UC-01)
	public Patient findPatient(String insuranceNumber) {
		List<Patient> found = query(selectSql()
				+ " WHERE insurance_number = ? COLLATE NOCASE OR ramq_number = ? COLLATE NOCASE", insuranceNumber,
				insuranceNumber);
		return found.isEmpty() ? null : found.get(0);
	}

	public Patient findPatientById(int patientId) {
		return find(patientId);
	}

	@Override
	protected Patient load(ResultSet row) throws SQLException {
		Patient patient = new Patient(row.getString("password"), row.getString("first_name"),
				row.getString("last_name"), LocalDate.parse(row.getString("date_of_birth")),
				row.getString("phone_number"), row.getString("ramq_number"), row.getString("insurance_provider"),
				row.getString("insurance_number"));
		patient.setId(row.getInt("user_id"));
		return patient;
	}

	@Override
	protected void doInsert(Patient patient) throws SQLException {
		execute("INSERT INTO user (user_id, password, first_name, last_name) VALUES (?, ?, ?, ?)", patient.getId(),
				patient.getPassword(), patient.getFirstName(), patient.getLastName());
		execute("INSERT INTO patient (user_id, date_of_birth, phone_number, ramq_number, insurance_provider, "
				+ "insurance_number) VALUES (?, ?, ?, ?, ?, ?)", patient.getId(), patient.getDateOfBirth(),
				patient.getPhoneNumber(), patient.getRamqNumber(), patient.getInsuranceProvider(),
				patient.getInsuranceNumber());
	}

	@Override
	protected void doUpdate(Patient patient) throws SQLException {
		execute("UPDATE user SET password = ?, first_name = ?, last_name = ? WHERE user_id = ?",
				patient.getPassword(), patient.getFirstName(), patient.getLastName(), patient.getId());
		execute("UPDATE patient SET date_of_birth = ?, phone_number = ?, ramq_number = ?, insurance_provider = ?, "
				+ "insurance_number = ? WHERE user_id = ?", patient.getDateOfBirth(), patient.getPhoneNumber(),
				patient.getRamqNumber(), patient.getInsuranceProvider(), patient.getInsuranceNumber(),
				patient.getId());
	}

	@Override
	protected String selectSql() {
		return "SELECT * FROM patient JOIN user USING (user_id)";
	}

	@Override
	protected String tableName() {
		return "patient";
	}

	@Override
	protected String idColumn() {
		return "user_id";
	}

	@Override
	protected int idOf(Patient patient) {
		return patient.getId();
	}
}
