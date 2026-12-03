package appointmenttracking;

public class StaffResourceRole extends Resource {
    private String roleTitle;

    public StaffResourceRole(String name, String roleTitle) {
        super(name);
        this.roleTitle = roleTitle;
    }

    public String getRoleTitle() {
        return roleTitle;
    }
}
