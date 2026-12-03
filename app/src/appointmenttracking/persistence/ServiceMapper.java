package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

import appointmenttracking.MedicalService;
import appointmenttracking.Resource;

public class ServiceMapper extends AbstractMapper<MedicalService> {

	private ResourceMapper resourceMapper;

	public ServiceMapper(DatabaseConnection db, ResourceMapper resourceMapper) {
		super(db);
		this.resourceMapper = resourceMapper;
	}

	@Override
	protected MedicalService load(ResultSet row) throws SQLException {
		MedicalService service = new MedicalService(row.getInt("service_id"), row.getString("name"),
				row.getInt("duration"), row.getInt("referral") == 1);
		for (Resource resource : resourceMapper.findByService(service.getServiceId())) {
			service.addRequiredResource(resource);
		}
		return service;
	}

	@Override
	protected void doInsert(MedicalService service) throws SQLException {
		execute("INSERT INTO medical_service (service_id, name, duration, referral) VALUES (?, ?, ?, ?)",
				service.getServiceId(), service.getName(), service.getDuration(), service.requiresReferral());
		saveRequiredResources(service);
	}

	@Override
	protected void doUpdate(MedicalService service) throws SQLException {
		execute("UPDATE medical_service SET name = ?, duration = ?, referral = ? WHERE service_id = ?",
				service.getName(), service.getDuration(), service.requiresReferral(), service.getServiceId());
		saveRequiredResources(service);
	}

	// the service_resource rows are rewritten from the service's list
	private void saveRequiredResources(MedicalService service) throws SQLException {
		execute("DELETE FROM service_resource WHERE service_id = ?", service.getServiceId());
		for (Resource resource : service.getRequiredResources()) {
			execute("INSERT INTO service_resource (service_id, resource_id) VALUES (?, ?)", service.getServiceId(),
					resource.getResourceId());
		}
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
