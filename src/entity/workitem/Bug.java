package entity.workitem;
import entity.user.User;
public class Bug extends WorkItem {
    private String severity; // e.g., High, Medium, Low
    private String stepsToReproduce;

    public Bug(int id, String title, String description, User creator, String severity) {
        super(id, title, description, creator);
        this.severity = severity;
        this.stepsToReproduce = ""; // Default empty, to be populated by QA
    }
    // --- Getters and Setters ---
    public String getSeverity() {
        return severity;
    }
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    public String getStepsToReproduce() {
        return stepsToReproduce;
    }
    public void setStepsToReproduce(String stepsToReproduce) {
        this.stepsToReproduce = stepsToReproduce;
    }
    @Override
    public String getWorkItemType() {
        return "BUG";
    }

    @Override
    public String toString() {
        return String.format("[Bug #%d] %s | Severity: %s | Status: %s",
                getId(), getTitle(), severity, getStatus());
    }
}