package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;

import appointmenttracking.Appointment;
import appointmenttracking.Resource;
import appointmenttracking.types.AppointmentStatus;

public class AppointmentMapper extends AbstractMapper<Appointment> {

	private PatientMapper patientMapper;
	private HealthcareProfessionalMapper hcpMapper;
	private ServiceMapper serviceMapper;
	private TimeSlotMapper timeSlotMapper;
	private ReferralMapper referralMapper;
	private StaffMapper staffMapper;
	private ResourceMapper resourceMapper;

	public AppointmentMapper(DatabaseConnection db, PatientMapper patientMapper,
			HealthcareProfessionalMapper hcpMapper, ServiceMapper serviceMapper, TimeSlotMapper timeSlotMapper,
			ReferralMapper referralMapper, StaffMapper staffMapper, ResourceMapper resourceMapper) {
		super(db);
		this.patientMapper = patientMapper;
		this.hcpMapper = hcpMapper;
		this.serviceMapper = serviceMapper;
		this.timeSlotMapper = timeSlotMapper;
		this.referralMapper = referralMapper;
		this.staffMapper = staffMapper;
		this.resourceMapper = resourceMapper;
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
		appointment.setAdditionalNotes(row.getString("additional_notes"));

		int referralId = row.getInt("referral_id");
		if (!row.wasNull()) {
			appointment.setReferral(referralMapper.find(referralId));
		}
		int staffId = row.getInt("booked_by_staff_id");
		if (!row.wasNull()) {
			appointment.setBookedBy(staffMapper.find(staffId));
		}
		// allocateResource only accepts booked appointments, a canceled one has nothing to hold anyway
		if (appointment.getStatus() == AppointmentStatus.Booked) {
			for (Resource resource : resourceMapper.findByAppointment(appointment.getAppointmentId())) {
				appointment.allocateResource(resource);
			}
		}
		return appointment;
	}

	@Override
	protected void doInsert(Appointment appointment) throws SQLException {
		execute("INSERT INTO appointment (appointment_id, patient_id, slot_id, service_id, referral_id, "
				+ "booked_by_staff_id, status, arrival_time, additional_notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
				appointment.getAppointmentId(), appointment.getPatient().getId(), appointment.getSlot().getSlotId(),
				appointment.getService().getServiceId(), referralIdOf(appointment), staffIdOf(appointment),
				appointment.getStatus(), appointment.getArrivalTime(), appointment.getAdditionalNotes());
		saveResources(appointment);
	}

	@Override
	protected void doUpdate(Appointment appointment) throws SQLException {
		execute("UPDATE appointment SET referral_id = ?, booked_by_staff_id = ?, status = ?, arrival_time = ?, "
				+ "additional_notes = ? WHERE appointment_id = ?", referralIdOf(appointment),
				staffIdOf(appointment), appointment.getStatus(), appointment.getArrivalTime(),
				appointment.getAdditionalNotes(), appointment.getAppointmentId());
		saveResources(appointment);
	}

	// the appointment_resource rows are rewritten from the allocated resources
	private void saveResources(Appointment appointment) throws SQLException {
		execute("DELETE FROM appointment_resource WHERE appointment_id = ?", appointment.getAppointmentId());
		for (Resource resource : appointment.getResources()) {
			execute("INSERT INTO appointment_resource (appointment_id, resource_id) VALUES (?, ?)",
					appointment.getAppointmentId(), resource.getResourceId());
		}
	}

	// null when the appointment has no referral / was not booked by staff
	private Integer referralIdOf(Appointment appointment) {
		return appointment.getReferral() == null ? null : appointment.getReferral().getReferralId();
	}

	private Integer staffIdOf(Appointment appointment) {
		return appointment.getBookedBy() == null ? null : appointment.getBookedBy().getId();
	}

	// the professional is not stored on the appointment: it is
	// time_slot.professional_id (Data Model)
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