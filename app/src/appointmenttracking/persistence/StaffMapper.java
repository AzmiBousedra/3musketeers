package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

import appointmenttracking.AdministrativeStaff;

public class StaffMapper extends AbstractMapper<AdministrativeStaff> {

	public StaffMapper(DatabaseConnection db) {
		super(db);
	}

	@Override
	protected AdministrativeStaff load(ResultSet row) throws SQLException {
		AdministrativeStaff staff = new AdministrativeStaff(row.getString("password"), row.getString("first_name"),
				row.getString("last_name"), row.getString("role"));
		staff.setId(row.getInt("user_id"));
		return staff;
	}

	@Override
	protected void doInsert(AdministrativeStaff staff) throws SQLException {
		execute("INSERT INTO user (user_id, password, first_name, last_name) VALUES (?, ?, ?, ?)", staff.getId(),
				staff.getPassword(), staff.getFirstName(), staff.getLastName());
		execute("INSERT INTO administrative_staff (user_id, role) VALUES (?, ?)", staff.getId(), staff.getRole());
	}

	@Override
	protected void doUpdate(AdministrativeStaff staff) throws SQLException {
		execute("UPDATE user SET password = ?, first_name = ?, last_name = ? WHERE user_id = ?", staff.getPassword(),
				staff.getFirstName(), staff.getLastName(), staff.getId());
		execute("UPDATE administrative_staff SET role = ? WHERE user_id = ?", staff.getRole(), staff.getId());
	}

	@Override
	protected String selectSql() {
		return "SELECT * FROM administrative_staff JOIN user USING (user_id)";
	}

	@Override
	protected String tableName() {
		return "administrative_staff";
	}

	@Override
	protected String idColumn() {
		return "user_id";
	}

	@Override
	protected int idOf(AdministrativeStaff staff) {
		return staff.getId();
	}
}
