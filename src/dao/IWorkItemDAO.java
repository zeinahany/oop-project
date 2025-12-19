package dao;
import entity.workitem.WorkItem;
import entity.workitem.Epic;
import entity.workitem.Story;
import entity.workitem.Task;
import entity.workitem.Bug;
import java.util.List;
public interface IWorkItemDAO extends IDAO<WorkItem> {
    List<WorkItem> findItemsByStatus(String status);
    List<WorkItem> findItemsByAssignee(int userGlobalId);
    List<Epic> findAllEpics();
    List<Story> findStoriesByEpicId(int epicId);
    List<Task> findTasksByStoryId(int storyId);
    List<Bug> findAllBugs();
}