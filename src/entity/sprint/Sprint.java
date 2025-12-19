package entity.sprint;
import entity.workitem.WorkItem;
import entity.user.TechnicalStaff;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class Sprint {
    private int id;
    private String objective;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<WorkItem> committedWork;
    private List<TechnicalStaff> assignedTeam;
    public Sprint(int id, String objective, LocalDate start, LocalDate end) {
        this.id = id;
        this.objective = objective;
        this.startDate = start;
        this.endDate = end;
        this.committedWork = new ArrayList<>();
        this.assignedTeam = new ArrayList<>();
    }
    // --- Getters ---
    public int getId() { return id; }
    public String getObjective() { return objective; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public List<WorkItem> getCommittedWork() { return committedWork; }
    public List<TechnicalStaff> getAssignedTeam() { return assignedTeam; }
    // --- Setters (Allowing Scrum Master to edit sprint details) ---
    public void setObjective(String objective) { this.objective = objective; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    // --- Composition Helpers ---
    public void addWorkItem(WorkItem item) {
        this.committedWork.add(item);
    }
    public void addTeamMember(TechnicalStaff member) {
        this.assignedTeam.add(member);
    }
    public int calculateTotalHours() {
        return committedWork.stream()
                .filter(w -> w instanceof entity.workitem.Task)
                .mapToInt(w -> ((entity.workitem.Task) w).getEstimatedHours())
                .sum();
    }
}