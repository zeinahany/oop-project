package entity.user;
public class Stakeholder extends User {
    public Stakeholder(int globalId, int roleId, String username, String password) {
        super(globalId, roleId, username, password, "Stakeholder");
    }
    @Override
    public String displayDashboard() {
        return "Stakeholder Dashboard: View overall progress and create Epics.";
    }
}