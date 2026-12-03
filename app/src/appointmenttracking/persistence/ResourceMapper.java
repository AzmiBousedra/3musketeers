package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import appointmenttracking.Equipment;
import appointmenttracking.Resource;
import appointmenttracking.Room;
import appointmenttracking.StaffResourceRole;
import appointmenttracking.types.EquipmentType;

// Room, Equipment and StaffResourceRole share the resource table (Single Table
// Inheritance), resource_type tells which subclass a row is.
public class ResourceMapper extends AbstractMapper<Resource> {

	public ResourceMapper(DatabaseConnection db) {
		super(db);
	}

	// required resources of a service (service_resource association table)
	public List<Resource> findByService(int serviceId) {
		return query("SELECT resource.* FROM resource JOIN service_resource USING (resource_id) "
				+ "WHERE service_id = ? ORDER BY resource_id", serviceId);
	}

	// resources allocated to an appointment (appointment_resource association table)
	public List<Resource> findByAppointment(int appointmentId) {
		return query("SELECT resource.* FROM resource JOIN appointment_resource USING (resource_id) "
				+ "WHERE appointment_id = ? ORDER BY resource_id", appointmentId);
	}

	@Override
	protected Resource load(ResultSet row) throws SQLException {
		String name = row.getString("name");
		Resource resource = switch (row.getString("resource_type")) {
			case "Room" -> new Room(name, row.getString("room_number"));
			case "Equipment" -> new Equipment(name,
					EquipmentType.valueOf(row.getString("equipment_type").replace(' ', '_')));
			default -> new StaffResourceRole(name, row.getString("role_title"));
		};
		resource.setResourceId(row.getInt("resource_id"));
		return resource;
	}

	@Override
	protected void doInsert(Resource resource) throws SQLException {
		// only the subclass's own column is filled, the others stay null
		String roomNumber = resource instanceof Room room ? room.getRoomNumber() : null;
		// the Data Model writes "Life Support" with a space, the enum can't
		String equipmentType = resource instanceof Equipment equipment
				? equipment.getEquipmentType().name().replace('_', ' ')
				: null;
		String roleTitle = resource instanceof StaffResourceRole role ? role.getRoleTitle() : null;
		execute("INSERT INTO resource (resource_id, name, resource_type, room_number, equipment_type, role_title) "
				+ "VALUES (?, ?, ?, ?, ?, ?)", resource.getResourceId(), resource.getName(),
				resource.getClass().getSimpleName(), roomNumber, equipmentType, roleTitle);
	}

	@Override
	protected void doUpdate(Resource resource) throws SQLException {
		execute("UPDATE resource SET name = ? WHERE resource_id = ?", resource.getName(), resource.getResourceId());
	}

	@Override
	protected String tableName() {
		return "resource";
	}

	@Override
	protected String idColumn() {
		return "resource_id";
	}

	@Override
	protected int idOf(Resource resource) {
		return resource.getResourceId();
	}
}
