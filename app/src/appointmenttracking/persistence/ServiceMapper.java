package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

import appointmenttracking.MedicalService;

public class ServiceMapper extends AbstractMapper<MedicalService> {

	public ServiceMapper(DatabaseConnection db) {
		super(db);
	}

	@Override
	protected MedicalService load(ResultSet row) throws SQLException {
		return new MedicalService(row.getInt("service_id"), row.getString("name"), row.getInt("duration"),
				row.getInt("referral") == 1);
	}

	@Override
	protected void doInsert(MedicalService service) throws SQLException {
		execute("INSERT INTO medical_service (service_id, name, duration, referral) VALUES (?, ?, ?, ?)",
				service.getServiceId(), service.getName(), service.getDuration(), service.requiresReferral());
	}

	@Override
	protected void doUpdate(MedicalService service) throws SQLException {
		execute("UPDATE medical_service SET name = ?, duration = ?, referral = ? WHERE service_id = ?",
				service.getName(), service.getDuration(), service.requiresReferral(), service.getServiceId());
	}

	@Override
	protected String tableName() {
		return "medical_service";
	}

	@Override
	protected String idColumn() {
		return "service_id";
	}

	@Override
	protected int idOf(MedicalService service) {
		return service.getServiceId();
	}
}
