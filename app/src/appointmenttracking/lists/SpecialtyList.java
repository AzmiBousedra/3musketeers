package appointmenttracking.lists;

import java.util.List;

import appointmenttracking.Specialty;
import appointmenttracking.persistence.SpecialtyMapper;

public class SpecialtyList {

	private List<Specialty> specialties;
	private SpecialtyMapper specialtyMapper;

	public SpecialtyList(SpecialtyMapper specialtyMapper) {
		this.specialtyMapper = specialtyMapper;
		this.specialties = specialtyMapper.findAll();
	}

	public void addSpecialty(Specialty specialty) {
		specialtyMapper.insert(specialty);
		specialties.add(specialty);
	}

	public Specialty findSpecialty(String name) {
		for (Specialty specialty : specialties) {
			if (specialty.getName().equalsIgnoreCase(name)) {
				return specialty;
			}
		}
		return null;
	}

	public List<Specialty> getSpecialties() {
		return specialties;
	}
}
