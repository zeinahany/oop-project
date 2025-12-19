package entity.workitem;
import entity.user.User;
import entity.user.TechnicalStaff;
import java.time.LocalDateTime;
public abstract class WorkItem {
    private int id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private User creator;
    private TechnicalStaff assignee;
    private LocalDateTime dateCreated;
    private static final String DEFAULT_STATUS = "To Do";
    private static final String DEFAULT_PRIORITY = "Medium";
    public WorkItem(int id, String title, String description, User creator) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.creator = creator;
        this.status = DEFAULT_STATUS;
        this.priority = DEFAULT_PRIORITY;
        this.dateCreated = LocalDateTime.now();
    }
    // --- Getters ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public User getCreator() { return creator; }
    public TechnicalStaff getAssignee() { return assignee; }
    public LocalDateTime getDateCreated() { return dateCreated; }
    // --- Setters ---
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setAssignee(TechnicalStaff assignee) { this.assignee = assignee; }
    /**
     * Polymorphic method to identify the specific subclass type.
     */
    public abstract String getWorkItemType();
    @Override
    public String toString() {
        return String.format("[%s #%d] %s | Status: %s | Priority: %s",
                getWorkItemType(), id, title, status, priority);
    }
}