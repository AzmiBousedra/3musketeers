package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;

import appointmenttracking.Appointment;
import appointmenttracking.types.AppointmentStatus;

public class AppointmentMapper extends AbstractMapper<Appointment> {

	private PatientMapper patientMapper;
	private HealthcareProfessionalMapper hcpMapper;
	private ServiceMapper serviceMapper;
	private TimeSlotMapper timeSlotMapper;

	public AppointmentMapper(DatabaseConnection db, PatientMapper patientMapper,
			HealthcareProfessionalMapper hcpMapper, ServiceMapper serviceMapper, TimeSlotMapper timeSlotMapper) {
		super(db);
		this.patientMapper = patientMapper;
		this.hcpMapper = hcpMapper;
		this.serviceMapper = serviceMapper;
		this.timeSlotMapper = timeSlotMapper;
	}

	@Override
	protected Appointment load(ResultSet row) throws SQLException {
		Appointment appointment = new Appointment(patientMapper.find(row.getInt("patient_id")),
				hcpMapper.find(row.getInt("professional_id")), serviceMapper.find(row.getInt("service_id")),
				timeSlotMapper.find(row.getInt("slot_id")));
		appointment.setAppointmentId(row.getInt("appointment_id"));
		appointment.setStatus(AppointmentStatus.valueOf(row.getString("status")));
		String arrivalTime = row.getString("arrival_time");
		if (arrivalTime != null) {
			appointment.setArrivalTime(LocalTime.parse(arrivalTime));
		}
		return appointment;
	}

	@Override
	protected void doInsert(Appointment appointment) throws SQLException {
		execute("INSERT INTO appointment (appointment_id, patient_id, slot_id, service_id, status, arrival_time) "
				+ "VALUES (?, ?, ?, ?, ?, ?)", appointment.getAppointmentId(), appointment.getPatient().getId(),
				appointment.getSlot().getSlotId(), appointment.getService().getServiceId(), appointment.getStatus(),
				appointment.getArrivalTime());
	}

	@Override
	protected void doUpdate(Appointment appointment) throws SQLException {
		execute("UPDATE appointment SET status = ?, arrival_time = ? WHERE appointment_id = ?",
				appointment.getStatus(), appointment.getArrivalTime(), appointment.getAppointmentId());
	}

	// the professional is not stored on the appointment: it is time_slot.professional_id (Data Model)
	@Override
	protected String selectSql() {
		return "SELECT appointment.*, time_slot.professional_id FROM appointment JOIN time_slot USING (slot_id)";
	}

	@Override
	protected String tableName() {
		return "appointment";
	}

	@Override
	protected String idColumn() {
		return "appointment_id";
	}

	@Override
	protected int idOf(Appointment appointment) {
		return appointment.getAppointmentId();
	}
}
