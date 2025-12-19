package entity.user;
public class Developer extends TechnicalStaff {
    public Developer(int globalId, int roleId, String username, String password) {
        super(globalId, roleId, username, password, "Developer");
    }
    @Override
    public String displayDashboard() {
        return "Developer Dashboard: View assigned Tasks, update statuses, and fix Bugs.";
    }
}