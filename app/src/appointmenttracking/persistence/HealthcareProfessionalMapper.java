package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

import appointmenttracking.HealthcareProfessional;
import appointmenttracking.TimeSlot;

public class HealthcareProfessionalMapper extends AbstractMapper<HealthcareProfessional> {

	private SpecialtyMapper specialtyMapper;
	private TimeSlotMapper timeSlotMapper;

	public HealthcareProfessionalMapper(DatabaseConnection db, SpecialtyMapper specialtyMapper,
			TimeSlotMapper timeSlotMapper) {
		super(db);
		this.specialtyMapper = specialtyMapper;
		this.timeSlotMapper = timeSlotMapper;
	}

	@Override
	protected HealthcareProfessional load(ResultSet row) throws SQLException {
		HealthcareProfessional hcp = new HealthcareProfessional(row.getString("password"),
				row.getString("first_name"), row.getString("last_name"), row.getString("title"),
				row.getInt("external") == 1, specialtyMapper.find(row.getInt("specialty_id")));
		hcp.setId(row.getInt("user_id"));
		for (TimeSlot slot : timeSlotMapper.findByProfessional(hcp.getId())) {
			hcp.getAvailability().addTimeSlot(slot);
		}
		return hcp;
	}

	@Override
	protected void doInsert(HealthcareProfessional hcp) throws SQLException {
		execute("INSERT INTO user (user_id, password, first_name, last_name) VALUES (?, ?, ?, ?)", hcp.getId(),
				hcp.getPassword(), hcp.getFirstName(), hcp.getLastName());
		execute("INSERT INTO healthcare_professional (user_id, specialty_id, title, external) VALUES (?, ?, ?, ?)",
				hcp.getId(), hcp.getSpecialty().getSpecialtyId(), hcp.getTitle(), hcp.isExternal());
		saveTimeSlots(hcp);
	}

	@Override
	protected void doUpdate(HealthcareProfessional hcp) throws SQLException {
		execute("UPDATE user SET password = ?, first_name = ?, last_name = ? WHERE user_id = ?", hcp.getPassword(),
				hcp.getFirstName(), hcp.getLastName(), hcp.getId());
		execute("UPDATE healthcare_professional SET specialty_id = ?, title = ?, external = ? WHERE user_id = ?",
				hcp.getSpecialty().getSpecialtyId(), hcp.getTitle(), hcp.isExternal(), hcp.getId());
		saveTimeSlots(hcp);
	}

	private void saveTimeSlots(HealthcareProfessional hcp) throws SQLException {
		for (TimeSlot slot : hcp.getAvailability().getTimeSlots()) {
			timeSlotMapper.insert(slot, hcp.getId());
		}
	}

	@Override
	protected String selectSql() {
		return "SELECT * FROM healthcare_professional JOIN user USING (user_id)";
	}

	@Override
	protected String tableName() {
		return "healthcare_professional";
	}

	@Override
	protected String idColumn() {
		return "user_id";
	}

	@Override
	protected int idOf(HealthcareProfessional hcp) {
		return hcp.getId();
	}
}
