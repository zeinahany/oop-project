package entity.user;
public class QAengineer extends TechnicalStaff {
    public QAengineer(int globalId, int roleId, String username, String password) {
        super(globalId, roleId, username, password, "QAengineer");
    }
    @Override
    public String displayDashboard() {
        return "QA Dashboard: Report new Bugs and verify fixes marked 'Ready for QA'.";
    }
}