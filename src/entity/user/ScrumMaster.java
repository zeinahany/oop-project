package entity.user;
public class ScrumMaster extends User {
    public ScrumMaster(int globalId, int roleId, String username, String password) {
        super(globalId, roleId, username, password, "ScrumMaster");
    }
    @Override
    public String displayDashboard() {
        return "Scrum Master Dashboard: Manage Sprints, Stories, and team capacity.";
    }
}