package appointmenttracking.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import appointmenttracking.AppointmentOffer;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.Specialty;
import appointmenttracking.WaitlistEntry;
import appointmenttracking.types.OfferStatus;
import appointmenttracking.types.Priority;
import appointmenttracking.types.ReferralType;
import appointmenttracking.types.WaitlistStatus;

// Offers have no mapper of their own, they are loaded and saved with their entry
// (Dependent Mapping), so the entry's appointment_offer rows are rewritten on every save.
public class WaitlistEntryMapper extends AbstractMapper<WaitlistEntry> {

	private PatientMapper patientMapper;
	private ServiceMapper serviceMapper;
	private HealthcareProfessionalMapper hcpMapper;
	private SpecialtyMapper specialtyMapper;
	private TimeSlotMapper timeSlotMapper;
	private AppointmentMapper appointmentMapper;

	public WaitlistEntryMapper(DatabaseConnection db, PatientMapper patientMapper, ServiceMapper serviceMapper,
			HealthcareProfessionalMapper hcpMapper, SpecialtyMapper specialtyMapper, TimeSlotMapper timeSlotMapper,
			AppointmentMapper appointmentMapper) {
		super(db);
		this.patientMapper = patientMapper;
		this.serviceMapper = serviceMapper;
		this.hcpMapper = hcpMapper;
		this.specialtyMapper = specialtyMapper;
		this.timeSlotMapper = timeSlotMapper;
		this.appointmentMapper = appointmentMapper;
	}

	@Override
	protected WaitlistEntry load(ResultSet row) throws SQLException {
		int professionalId = row.getInt("preferred_professional_id");
		HealthcareProfessional professional = row.wasNull() ? null : hcpMapper.find(professionalId);
		int specialtyId = row.getInt("preferred_specialty_id");
		Specialty specialty = row.wasNull() ? null : specialtyMapper.find(specialtyId);
		String start = row.getString("preferred_start_date");
		String end = row.getString("preferred_end_date");
		String referralType = row.getString("referral_type");

		WaitlistEntry entry = new WaitlistEntry(patientMapper.find(row.getInt("patient_id")),
				serviceMapper.find(row.getInt("service_id")), professional, specialty,
				start == null ? null : LocalDate.parse(start), end == null ? null : LocalDate.parse(end),
				referralType == null ? null : ReferralType.valueOf(referralType), row.getString("description"));
		entry.setEntryId(row.getInt("entry_id"));
		entry.setDateAdded(LocalDate.parse(row.getString("date_added")));
		entry.setPriority(Priority.valueOf(row.getString("priority")));
		entry.setStatus(WaitlistStatus.valueOf(row.getString("status")));
		loadOffers(entry);
		return entry;
	}

	private void loadOffers(WaitlistEntry entry) throws SQLException {
		try (PreparedStatement statement = db.getConnection()
				.prepareStatement("SELECT * FROM appointment_offer WHERE entry_id = ? ORDER BY offer_id")) {
			statement.setInt(1, entry.getEntryId());
			try (ResultSet row = statement.executeQuery()) {
				while (row.next()) {
					AppointmentOffer offer = new AppointmentOffer(entry, timeSlotMapper.find(row.getInt("slot_id")));
					offer.setOfferId(row.getInt("offer_id"));
					offer.setOfferDate(LocalDate.parse(row.getString("offer_date")));
					offer.setStatus(OfferStatus.valueOf(row.getString("status")));
					int appointmentId = row.getInt("appointment_id");
					if (!row.wasNull()) {
						offer.setAppointment(appointmentMapper.find(appointmentId));
					}
					entry.addOffer(offer);
				}
			}
		}
	}

	@Override
	protected void doInsert(WaitlistEntry entry) throws SQLException {
		execute("INSERT INTO waitlist_entry (entry_id, patient_id, service_id, preferred_professional_id, "
				+ "preferred_specialty_id, priority, referral_type, description, date_added, preferred_start_date, "
				+ "preferred_end_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", entry.getEntryId(),
				entry.getPatient().getId(), entry.getService().getServiceId(),
				entry.getPreferredProfessional() == null ? null : entry.getPreferredProfessional().getId(),
				entry.getPreferredSpecialty() == null ? null : entry.getPreferredSpecialty().getSpecialtyId(),
				entry.getPriority(), entry.getReferralType(), entry.getDescription(), entry.getDateAdded(),
				entry.getPreferredStartDate(), entry.getPreferredEndDate(), entry.getStatus());
		saveOffers(entry);
	}

	// only priority and status change after an entry is created
	@Override
	protected void doUpdate(WaitlistEntry entry) throws SQLException {
		execute("UPDATE waitlist_entry SET priority = ?, status = ? WHERE entry_id = ?", entry.getPriority(),
				entry.getStatus(), entry.getEntryId());
		saveOffers(entry);
	}

	private void saveOffers(WaitlistEntry entry) throws SQLException {
		execute("DELETE FROM appointment_offer WHERE entry_id = ?", entry.getEntryId());
		for (AppointmentOffer offer : entry.getOffers()) {
			execute("INSERT INTO appointment_offer (offer_id, entry_id, slot_id, appointment_id, offer_date, status) "
					+ "VALUES (?, ?, ?, ?, ?, ?)", offer.getOfferId(), entry.getEntryId(),
					offer.getSlot().getSlotId(),
					offer.getAppointment() == null ? null : offer.getAppointment().getAppointmentId(),
					offer.getOfferDate(), offer.getStatus());
		}
	}

	@Override
	protected String tableName() {
		return "waitlist_entry";
	}

	@Override
	protected String idColumn() {
		return "entry_id";
	}

	@Override
	protected int idOf(WaitlistEntry entry) {
		return entry.getEntryId();
	}
}
