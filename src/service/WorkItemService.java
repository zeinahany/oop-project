package service;

import dao.IUserDAO;
import dao.IWorkItemDAO;
import database.AppDataBase;
import entity.user.*;
import entity.workitem.*;
import java.util.List;
import java.util.stream.Collectors;
public class WorkItemService {
    private final IWorkItemDAO workItemDAO;
    @SuppressWarnings("unused")
    private final IUserDAO userDAO;

    /**
     * Constructor using Dependency Injection for DAOs.
     */
    public WorkItemService(IWorkItemDAO workItemDAO, IUserDAO userDAO) {
        this.workItemDAO = workItemDAO;
        this.userDAO = userDAO;
    }
    /**
     * Creates a high-level Epic.
     * Requirement: Initiated by Stakeholders or Scrum Masters.
     */
    public Epic createEpic(String title, String description, User creator) {
        if (!(creator instanceof Stakeholder || creator instanceof ScrumMaster)) {
            throw new BusinessRuleException("Access Denied: Only Stakeholders or Scrum Masters can create Epics.");
        }
        int newId = AppDataBase.getNextWorkItemId();
        // Uses getGlobalId() to satisfy the Dual-ID requirement for strict accountability
        Epic newEpic = new Epic(newId, title, description, creator, creator.getGlobalId());

        return (Epic) workItemDAO.create(newEpic);
    }
    /**
     * Creates a Story and enforces Composition by linking it to a parent Epic.
     */
    public Story createStory(String title, String description, User creator, int parentEpicId) {
        if (!(creator instanceof ScrumMaster)) {
            throw new BusinessRuleException("Access Denied: Only Scrum Masters can create Stories.");
        }
        WorkItem parentItem = workItemDAO.findById(parentEpicId);
        if (!(parentItem instanceof Epic parentEpic)) {
            throw new BusinessRuleException("Cannot create Story: Parent Epic not found or ID is not an Epic.");
        }
        int newId = AppDataBase.getNextWorkItemId();
        Story newStory = new Story(newId, title, description, creator, parentEpicId);
        // Composition Rule: Update the parent container's internal list
        parentEpic.addStory(newStory);
        workItemDAO.update(parentEpic);
        return (Story) workItemDAO.create(newStory);
    }
    /**
     * Creates a Task. Can be standalone (null storyId) or a sub-task.
     * New rules:
     * - ScrumMaster: may create tasks (both standalone and under a story)
     * - Developer: may create tasks (standalone and sub-tasks under a Story)
     * - QAengineer: may NOT create tasks
     */
    public Task createTask(String title, String description, int hours, Integer storyId, User creator) {
        // Authorization rules:
        if (creator instanceof ScrumMaster) {
            // allowed
        } else if (creator instanceof Developer) {
            // Developers are allowed to create tasks (standalone or sub-task)
            // no further restriction here
        } else {
            // Anything else (including QAengineer) is not allowed to create tasks
            throw new BusinessRuleException("Access Denied: Only Developers or Scrum Masters can create Tasks.");
        }
        if (hours <= 0) {
            throw new BusinessRuleException("Task effort must be a positive number of hours.");
        }
        int newId = AppDataBase.getNextWorkItemId();
        Task newTask = new Task(newId, title, description, creator, hours);
        // If it's a sub-task, enforce the compositional link
        if (storyId != null) {
            WorkItem parent = workItemDAO.findById(storyId);
            if (parent instanceof Story story) {
                story.addTask(newTask);
                workItemDAO.update(story);
            } else {
                throw new BusinessRuleException("Invalid Parent: The provided ID is not a Story.");
            }
        }
        return (Task) workItemDAO.create(newTask);
    }
    /**
     * Creates a Bug.
     * Strict Rule: Only QA Engineers can officially report Bugs.
     */
    public Bug createBug(String title, String description, String severity, User reporter) {
        if (!(reporter instanceof QAengineer)) {
            throw new BusinessRuleException("Access Denied: Only QA Engineers are permitted to report Bugs.");
        }
        if (severity == null || severity.trim().isEmpty()) {
            throw new BusinessRuleException("Bug Reporting Error: Severity must be defined.");
        }
        int newId = AppDataBase.getNextWorkItemId();
        Bug newBug = new Bug(newId, title, description, reporter, severity);
        return (Bug) workItemDAO.create(newBug);
    }
    // --- Retrieval Methods ---
    public WorkItem getWorkItemById(int id) {
        return workItemDAO.findById(id);
    }
    /**
     * Retrieves all items created by a specific user using their Global ID.
     */
    public List<WorkItem> getWorkItemsByCreator(int userGlobalId) {
        return workItemDAO.findAll().stream()
                .filter(item -> item.getCreator() != null && item.getCreator().getGlobalId() == userGlobalId)
                .collect(Collectors.toList());
    }
    /**
     * Specialized retrieval for Epic-level tracking.
     */
    public List<Epic> getAllEpics() {
        return workItemDAO.findAllEpics();
    }

    // Small helper to reference the userDAO to avoid unused-field warnings in static analysis
    public int getKnownUserCount() {
        return userDAO.findAll().size();
    }
    // --- UI Helper Methods (non-breaking additions) ---
    /**
     * Returns all work items assigned to a particular user (by global id).
     */
    public List<WorkItem> getItemsAssignedTo(int userGlobalId) {
        return workItemDAO.findItemsByAssignee(userGlobalId).stream().collect(Collectors.toList());
    }
    /**
     * Returns all bugs in the system.
     */
    public List<Bug> getAllBugs() {
        return workItemDAO.findAllBugs();
    }
    /**
     * Returns unassigned work items (assignee == null).
     */
    public List<WorkItem> getUnassignedWorkItems() {
        return workItemDAO.findAll().stream()
                .filter(w -> w.getAssignee() == null)
                .collect(Collectors.toList());
    }
    /**
     * Assign a Bug to a QA engineer (UI-level helper). Stores mapping in AppDataBase.
     */
    public void assignBugToQA(int bugId, int qaGlobalId) {
        WorkItem item = workItemDAO.findById(bugId);
        User user = userDAO.findById(qaGlobalId);
        if (item == null || !(item instanceof Bug)) {
            throw new BusinessRuleException("Invalid Bug ID.");
        }
        if (!(user instanceof QAengineer)) {
            throw new BusinessRuleException("Invalid QA user.");
        }
        AppDataBase.assignBugToQA(bugId, qaGlobalId);
    }
    /**
     * Returns a stakeholder-centric progress metric based on completed Epics.
     * Definition: an Epic counts as "done" when it contains at least one Story and
     * every Task in every Story under the Epic is in TaskService.STATUS_DONE.
     * Progress = (number of done Epics / total Epics for stakeholder) * 100.0
     */
    public double getProjectProgressForStakeholder(int stakeholderGlobalId) {
        List<Epic> epics = workItemDAO.findAllEpics().stream()
                .filter(e -> e.getStakeholderId() == stakeholderGlobalId)
                .collect(Collectors.toList());
        if (epics.isEmpty()) return 0.0;
        int total = epics.size();
        int doneCount = 0;
        for (Epic e : epics) {
            List<Story> stories = e.getContainedStories();
            // An epic with no stories is not considered done
            if (stories == null || stories.isEmpty()) continue;
            boolean epicDone = true;
            for (Story s : stories) {
                List<Task> tasks = workItemDAO.findTasksByStoryId(s.getId());
                // If a story has no tasks, consider that story (and therefore epic) not done
                if (tasks == null || tasks.isEmpty()) { epicDone = false; break; }
                for (Task t : tasks) {
                    if (!TaskService.STATUS_DONE.equalsIgnoreCase(t.getStatus())) {
                        epicDone = false;
                        break;
                    }
                }
                if (!epicDone) break;
            }
            if (epicDone) doneCount++;
        }
        return (doneCount * 100.0) / total;
    }
    public List<Bug> getUnassignedBugs() {
        return workItemDAO.findAllBugs().stream().filter(b -> AppDataBase.getQaAssigneeForBug(b.getId()) == null).collect(Collectors.toList());
    }
    public List<WorkItem> getUnassignedTasks() {
        return workItemDAO.findAll().stream().filter(w -> w.getAssignee() == null && w instanceof Task).collect(Collectors.toList());
    }
    public List<User> getUsersByRole(String role) {
        return userDAO.findUsersByRole(role);
    }
    // Logic for breaking an Epic into a Story
    public void addStoryToEpic(int epicId, String storyTitle, User currentUser) throws BusinessRuleException {
        if (!(currentUser instanceof ScrumMaster)) {
            throw new BusinessRuleException("Access Denied: Only a Scrum Master can break down Epics into Stories.");
        }
        // delegate to createStory with empty description
        createStory(storyTitle, "Created from ScrumMaster UI", currentUser, epicId);
    }
    // Logic for breaking a Story into Tasks
    public void addTaskToStory(int storyId, String taskTitle, int hours, User currentUser) throws BusinessRuleException {
        // Allow ScrumMaster and Developers to create tasks under a Story
        if (!(currentUser instanceof ScrumMaster) && !(currentUser instanceof Developer)) {
            throw new BusinessRuleException("Access Denied: Only a Scrum Master or Developer can create tasks under a Story.");
        }
        // delegate to createTask with minimal description
        createTask(taskTitle, "Created from UI by ScrumMaster", hours, storyId, currentUser);
    }
    // New helper to return all stories across epics for UI
    public List<Story> getAllStories() {
        return workItemDAO.findAll().stream()
                .filter(w -> w instanceof Story)
                .map(w -> (Story) w)
                .collect(Collectors.toList());
    }

    public void assignTaskToQa(int workItemId, int qaGlobalId) {
        WorkItem item = workItemDAO.findById(workItemId);
        User user = userDAO.findById(qaGlobalId);
        if (item == null) throw new BusinessRuleException("Invalid Work Item ID.");
        if (!(user instanceof QAengineer)) throw new BusinessRuleException("Invalid QA user.");
        // Only tasks that are 'Ready for QA' are eligible
        if (!TaskService.STATUS_READY_FOR_QA.equalsIgnoreCase(item.getStatus())) {
            throw new BusinessRuleException("Only items in 'Ready for QA' status can be assigned to QA.");
        }
        AppDataBase.assignTaskToQA(workItemId, qaGlobalId);
        // Also set the assignee on the WorkItem object and persist via DAO for consistency
        item.setAssignee((TechnicalStaff) user);
        workItemDAO.update(item);
    }
    public List<WorkItem> getTasksReadyForQA() {
        return workItemDAO.findAll().stream()
                .filter(w -> TaskService.STATUS_READY_FOR_QA.equalsIgnoreCase(w.getStatus()))
                // Exclude items that already have a QA assigned via AppDataBase mapping
                .filter(w -> AppDataBase.getQaAssigneeForTask(w.getId()) == null)
                // Note: do not exclude items that currently have a developer assignee —
                // Scrum Masters should be able to assign a QA even if a Dev is still the assignee.
                .collect(Collectors.toList());
    }
    public List<WorkItem> getItemsAssignedToQA(int qaGlobalId) {
        // Collect tasks which have been assigned to this QA via the AppDataBase mapping
        List<WorkItem> items = workItemDAO.findAll().stream()
                .filter(w -> AppDataBase.getQaAssigneeForTask(w.getId()) != null && AppDataBase.getQaAssigneeForTask(w.getId()).equals(qaGlobalId))
                .collect(Collectors.toList());
        // Also include bugs explicitly assigned to this QA
        List<Bug> bugs = workItemDAO.findAllBugs().stream()
                .filter(b -> AppDataBase.getQaAssigneeForBug(b.getId()) != null && AppDataBase.getQaAssigneeForBug(b.getId()).equals(qaGlobalId))
                .collect(Collectors.toList());
        items.addAll(bugs);
        return items;
    }
}
