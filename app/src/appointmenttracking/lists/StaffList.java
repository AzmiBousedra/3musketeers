package appointmenttracking.lists;

import java.util.ArrayList;
import java.util.List;

import appointmenttracking.AdministrativeStaff;
import appointmenttracking.AvailabilityRange;
import appointmenttracking.HealthcareProfessional;
import appointmenttracking.Specialty;
import appointmenttracking.TimeSlot;

public class StaffList {

	private List<AdministrativeStaff> staff = new ArrayList<>();
	private List<HealthcareProfessional> professionals = new ArrayList<>();

	public void addStaff(AdministrativeStaff staffMember) {
		staff.add(staffMember);
	}

	public void addProfessional(HealthcareProfessional professional) {
		professionals.add(professional);
	}

	public void addTimeSlot(HealthcareProfessional professional, TimeSlot slot) {
		professional.getAvailability().addTimeSlot(slot);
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

	public List<HealthcareProfessional> findAvailableProfessional(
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
