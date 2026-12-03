package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

import appointmenttracking.HealthcareProfessional;
import appointmenttracking.Referral;
import appointmenttracking.Specialty;
import appointmenttracking.types.ReferralPriority;
import appointmenttracking.types.ReferralStatus;
import appointmenttracking.types.ReferralType;

public class ReferralMapper extends AbstractMapper<Referral> {

	private PatientMapper patientMapper;
	private HealthcareProfessionalMapper hcpMapper;
	private SpecialtyMapper specialtyMapper;

	public ReferralMapper(DatabaseConnection db, PatientMapper patientMapper, HealthcareProfessionalMapper hcpMapper,
			SpecialtyMapper specialtyMapper) {
		super(db);
		this.patientMapper = patientMapper;
		this.hcpMapper = hcpMapper;
		this.specialtyMapper = specialtyMapper;
	}

	@Override
	protected Referral load(ResultSet row) throws SQLException {
		int requestedProfessionalId = row.getInt("requested_professional_id");
		HealthcareProfessional requestedProfessional = row.wasNull() ? null : hcpMapper.find(requestedProfessionalId);
		int requestedSpecialtyId = row.getInt("requested_specialty_id");
		Specialty requestedSpecialty = row.wasNull() ? null : specialtyMapper.find(requestedSpecialtyId);
		return new Referral(row.getInt("referral_id"), row.getString("clinical_reason"),
				ReferralPriority.valueOf(row.getString("priority")), ReferralStatus.valueOf(row.getString("status")),
				ReferralType.valueOf(row.getString("type")), patientMapper.find(row.getInt("patient_id")),
				hcpMapper.find(row.getInt("referring_professional_id")), requestedProfessional, requestedSpecialty);
	}

	@Override
	protected void doInsert(Referral referral) throws SQLException {
		execute("INSERT INTO referral (referral_id, patient_id, referring_professional_id, requested_professional_id, "
				+ "requested_specialty_id, type, clinical_reason, priority, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
				referral.getReferralId(), referral.getPatient().getId(), referral.getReferringProfessional().getId(),
				referral.getRequestedProfessional() == null ? null : referral.getRequestedProfessional().getId(),
				referral.getRequestedSpecialty() == null ? null : referral.getRequestedSpecialty().getSpecialtyId(),
				referral.getType(), referral.getClinicalReason(), referral.getPriority(), referral.getStatus());
	}

	@Override
	protected void doUpdate(Referral referral) throws SQLException {
		execute("UPDATE referral SET clinical_reason = ?, priority = ?, status = ? WHERE referral_id = ?",
				referral.getClinicalReason(), referral.getPriority(), referral.getStatus(), referral.getReferralId());
	}

	@Override
	protected String tableName() {
		return "referral";
	}

	@Override
	protected String idColumn() {
		return "referral_id";
	}

	@Override
	protected int idOf(Referral referral) {
		return referral.getReferralId();
	}
}
