package entity.workitem;
import entity.user.User;
import java.util.ArrayList;
import java.util.List;
public class Epic extends WorkItem {
    private List<Story> containedStories;
    private int stakeholderId; // ID of the Stakeholder who owns/requested the Epic

    public Epic(int id, String title, String description, User creator, int stakeholderId) {
        super(id, title, description, creator);
        this.containedStories = new ArrayList<>();
        this.stakeholderId = stakeholderId;
    }
    // --- Composition Management ---
    /**
     * Retrieves the list of stories nested within this Epic.
     */
    public List<Story> getContainedStories() {
        return containedStories;
    }
    /**
     * Links a Story to this Epic.
     */
    public void addStory(Story story) {
        this.containedStories.add(story);
    }
    public int getStakeholderId() {
        return stakeholderId;
    }
    @Override
    public String getWorkItemType() {
        return "EPIC";
    }
    @Override
    public String toString() {
        return String.format("[Epic #%d] %s (Stories: %d)",
                getId(), getTitle(), containedStories.size());
    }
}