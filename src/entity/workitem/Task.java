package entity.workitem;
import entity.user.User;
public class Task extends WorkItem {
    private int estimatedHours;
    /** * If null, the task is "Standalone".
     * If populated, the task is a "Sub-task" belonging to a Story.
     */
    private Integer parentStoryId;
    public Task(int id, String title, String description, User creator, int estimatedHours) {
        super(id, title, description, creator);
        this.estimatedHours = estimatedHours;
    }
    // --- Getters ---
    public int getEstimatedHours() {
        return estimatedHours;
    }
    public Integer getParentStoryId() {
        return parentStoryId;
    }
    // --- Setters ---
    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }
    /**
     * Used by the Story.addTask() method to enforce the compositional link.
     */
    public void setParentStoryId(Integer parentStoryId) {
        this.parentStoryId = parentStoryId;
    }
    @Override
    public String getWorkItemType() {
        return "TASK";
    }
    @Override
    public String toString() {
        String type = (parentStoryId == null) ? "STANDALONE" : "SUB-TASK";
        return String.format("[%s Task #%d] %s | Hours: %d | Parent: %s",
                type, getId(), getTitle(), estimatedHours,
                (parentStoryId == null ? "None" : parentStoryId));
    }
}