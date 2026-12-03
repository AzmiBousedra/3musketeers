package appointmenttracking.lists;

import java.util.ArrayList;
import java.util.List;

import appointmenttracking.AdministrativeStaff;
import appointmenttracking.AvailabilityRange;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.Specialty;
import appointmenttracking.TimeSlot;
import appointmenttracking.persistence.HealthcareProfessionalMapper;
import appointmenttracking.persistence.StaffMapper;

public class StaffList {

	private List<AdministrativeStaff> staff;
	private List<HealthcareProfessional> professionals;
	private StaffMapper staffMapper;
	private HealthcareProfessionalMapper hcpMapper;

	public StaffList(StaffMapper staffMapper, HealthcareProfessionalMapper hcpMapper) {
		this.staffMapper = staffMapper;
		this.hcpMapper = hcpMapper;
		this.staff = staffMapper.findAll();
		this.professionals = hcpMapper.findAll();
	}

	public void addStaff(AdministrativeStaff staffMember) {
		staffMapper.insert(staffMember);
		staff.add(staffMember);
	}

	public void addProfessional(HealthcareProfessional professional) {
		hcpMapper.insert(professional);
		professionals.add(professional);
	}

	public void addTimeSlot(HealthcareProfessional hcp, TimeSlot slot) {
		hcp.getAvailability().addTimeSlot(slot);
		hcpMapper.update(hcp);
	}

	// persists slots added straight to the professional's Availability (UC-21)
	public void updateProfessional(HealthcareProfessional hcp) {
		hcpMapper.update(hcp);
	}

	public List<HealthcareProfessional> findProfessionals(Specialty specialty) {
		List<HealthcareProfessional> matchingProfessionals = new ArrayList<>();

		for (HealthcareProfessional professional : professionals) {

			if (professional.getSpecialty().getName().equalsIgnoreCase(specialty.getName())) {
				matchingProfessionals.add(professional);
			}
		}

		return matchingProfessionals;
	}

	public List<HealthcareProfessional> findAvailableProfessionals(
			Specialty specialty, AvailabilityRange range) {

		List<HealthcareProfessional> availableProfessionals = new ArrayList<>();

		for (HealthcareProfessional professional : findProfessionals(specialty)) {
			if (!professional.getAvailability().findAvailableSlots(range).isEmpty()) {
				availableProfessionals.add(professional);
			}
		}

		return availableProfessionals;
	}

	public HealthcareProfessional findProfessionalById(int id) {
		for (HealthcareProfessional professional : professionals) {
			if (professional.getId() == id) {
				return professional;
			}
		}
		return null;
	}

	public AdministrativeStaff findStaff(int id) {
		for (AdministrativeStaff staffMember : staff) {
			if (staffMember.getId() == id) {
				return staffMember;
			}
		}
		return null;
	}

	public List<HealthcareProfessional> getProfessionals() {
		return professionals;
	}
}
