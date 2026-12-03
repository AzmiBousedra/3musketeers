package appointmenttracking;

public class Specialty {

	private static int nextId = 1;

	private int specialtyId;
	private String name;

	public Specialty(String name) {
		this.specialtyId = nextId++;
		this.name = name;
	}

	// used by SpecialtyMapper when loading a stored specialty
	public void setSpecialtyId(int specialtyId) {
		this.specialtyId = specialtyId;
		nextId = Math.max(nextId, specialtyId + 1);
	}

	public int getSpecialtyId() {
		return specialtyId;
	}

	public String getName() {
		return name;
	}

	// specialties are compared by name (case-insensitive), as the lists do
	public boolean sameAs(Specialty other) {
		return other != null && name.equalsIgnoreCase(other.name);
	}
}