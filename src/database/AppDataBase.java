package database;
import entity.user.User;
import entity.workitem.WorkItem;
import entity.sprint.Sprint;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
public class AppDataBase {
    private static final List<User> USERS = new ArrayList<>();
    private static final List<WorkItem> WORK_ITEMS = new ArrayList<>();
    private static final List<Sprint> SPRINTS = new ArrayList<>();
    // Global User Counter (1, 2, 3...)
    private static int nextGlobalUserId = 1;
    // Role-Specific Counters (Dev 1, QA 1, Dev 2...)
    private static final Map<String, Integer> ROLE_COUNTERS = new HashMap<>();
    private static int nextWorkItemId = 1000;
    private static int nextSprintId = 1;
    // Mapping of bugId -> QA globalId for verification assignments (UI-level mapping)
    private static final Map<Integer, Integer> BUG_QA_ASSIGNMENTS = new HashMap<>();
    // Mapping of bugId -> parent work item id (e.g., the task/story that produced the bug)
    private static final Map<Integer, Integer> BUG_PARENT = new HashMap<>();
    // Mapping of workItemId -> QA globalId for verification assignments (tasks/stories that need QA)
    private static final Map<Integer, Integer> TASK_QA_ASSIGNMENTS = new HashMap<>();
    static {
        ROLE_COUNTERS.put("Developer", 1);
        ROLE_COUNTERS.put("QAengineer", 1);
        ROLE_COUNTERS.put("ScrumMaster", 1);
        ROLE_COUNTERS.put("Stakeholder", 1);
    }
    public static List<User> getUsers() { return USERS; }
    public static List<WorkItem> getWorkItems() { return WORK_ITEMS; }
    public static List<Sprint> getSprints() { return SPRINTS; }
    public static int getNextGlobalUserId() {
        return nextGlobalUserId++;
    }
    public static int getNextRoleId(String role) {
        int currentId = ROLE_COUNTERS.getOrDefault(role, 1);
        ROLE_COUNTERS.put(role, currentId + 1);
        return currentId;
    }
    public static int getNextWorkItemId() { return nextWorkItemId++; }
    public static int getNextSprintId() { return nextSprintId++; }
    // --- Bug QA assignment helpers ---
    public static void assignBugToQA(int bugId, int qaGlobalId) {
        BUG_QA_ASSIGNMENTS.put(bugId, qaGlobalId);
    }
    public static Integer getQaAssigneeForBug(int bugId) {
        return BUG_QA_ASSIGNMENTS.get(bugId);
    }
    public static Map<Integer,Integer> getAllBugQaAssignments() { return BUG_QA_ASSIGNMENTS; }
    public static void removeQaAssignmentForBug(int bugId) { BUG_QA_ASSIGNMENTS.remove(bugId); }
    // --- Bug parent mapping helpers ---
    public static void assignBugParent(int bugId, int parentWorkItemId) {
        BUG_PARENT.put(bugId, parentWorkItemId);
    }
    public static Integer getParentForBug(int bugId) {
        return BUG_PARENT.get(bugId);
    }
    public static Map<Integer,Integer> getAllBugParents() { return BUG_PARENT; }
    // --- Task QA assignment helpers ---
    public static void assignTaskToQA(int workItemId, int qaGlobalId) {
        TASK_QA_ASSIGNMENTS.put(workItemId, qaGlobalId);
    }
    public static Integer getQaAssigneeForTask(int workItemId) {
        return TASK_QA_ASSIGNMENTS.get(workItemId);
    }
    public static Map<Integer,Integer> getAllTaskQaAssignments() { return TASK_QA_ASSIGNMENTS; }
    public static void removeQaAssignmentForTask(int workItemId) { TASK_QA_ASSIGNMENTS.remove(workItemId); }
    private AppDataBase() { }
}