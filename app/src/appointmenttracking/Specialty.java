package appointmenttracking;

public class Specialty {

	private static int nextId = 1;

	private int specialtyId;
	private String name;

	public Specialty(String name) {
		this.specialtyId = nextId++;
		this.name = name;
	}

	public int getSpecialtyId() {
		return specialtyId;
	}

	public void setSpecialtyId(int specialtyId) {
		this.specialtyId = specialtyId;
		nextId = Math.max(nextId, specialtyId + 1);
	}

	public String getName() {
		return name;
	}
}
