package entity.workitem;

import entity.user.User;
import java.util.ArrayList;
import java.util.List;
public class Story extends WorkItem {
    private int parentEpicId;
    private List<Task> containedTasks = new ArrayList<>();

    public Story(int id, String title, String description, User creator, int epicId) {
        super(id, title, description, creator);
        this.parentEpicId = epicId;
    }
    // --- Composition Management ---
    public int getParentEpicId() {
        return parentEpicId;
    }
    public List<Task> getContainedTasks() {
        return containedTasks;
    }
    /**
     * Adds a Task to this Story and automatically sets the Task's parent ID
     * to ensure bidirectional compositional integrity.
     */
    public void addTask(Task task) {
        this.containedTasks.add(task);
        // Requirement: Enforce the link back to the parent Story
        task.setParentStoryId(this.getId());
    }
    @Override
    public String getWorkItemType() {
        return "STORY";
    }
    @Override
    public String toString() {
        return String.format("[Story #%d] %s (Sub-tasks: %d)",
                getId(), getTitle(), containedTasks.size());
    }
}