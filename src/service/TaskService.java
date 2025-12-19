package service;
import dao.IUserDAO;
import dao.IWorkItemDAO;
import entity.user.*;
import entity.workitem.*;
public class TaskService {
    private final IWorkItemDAO workItemDAO;
    private final IUserDAO userDAO;
    public static final String STATUS_TODO = "To Do";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_READY_FOR_QA = "Ready for QA";
    public static final String STATUS_DONE = "Done";
    public static final String STATUS_REOPENED = "Reopened";
    public TaskService(IWorkItemDAO workItemDAO, IUserDAO userDAO) {
        this.workItemDAO = workItemDAO;
        this.userDAO = userDAO;
    }
    public void changeStatus(int workItemId, String newStatus, User currentUser) throws BusinessRuleException {
        WorkItem item = workItemDAO.findById(workItemId);
        if (item == null) throw new BusinessRuleException("Work Item not found.");
        boolean isOwner = currentUser.equals(item.getAssignee());
        boolean isScrumMaster = currentUser instanceof ScrumMaster;
        boolean isQA = currentUser instanceof QAengineer;

        if (!isOwner && !isScrumMaster && !isQA) {
            throw new BusinessRuleException("Access Denied: Not authorized.");
        }
        // Only QA/SM can move to DONE or REOPENED
        if (STATUS_DONE.equalsIgnoreCase(newStatus) || STATUS_REOPENED.equalsIgnoreCase(newStatus)) {
            if (!isQA && !isScrumMaster) {
                throw new BusinessRuleException("Gatekeeper Rule: Only a QAengineer or SM can verify/reopen items.");
            }
        }
        if (item instanceof Bug) {
            handleBugWorkflow((Bug) item, newStatus, currentUser);
        } else {
            handleTaskWorkflow(item, newStatus, currentUser);
        }
        workItemDAO.update(item);
    }
    private void handleBugWorkflow(Bug bug, String newStatus, User currentUser) {
        if (STATUS_TODO.equals(bug.getStatus()) && STATUS_DONE.equalsIgnoreCase(newStatus)) {
            throw new BusinessRuleException("Workflow Error: Bugs must move through 'In Progress' before being closed.");
        }
        if (STATUS_DONE.equalsIgnoreCase(newStatus)) {
            releaseCapacity(bug, 8);
        } else if (STATUS_REOPENED.equalsIgnoreCase(newStatus)) {
            consumeCapacity(bug, 8);
        }
        bug.setStatus(newStatus);
    }
    private void handleTaskWorkflow(WorkItem task, String newStatus, User currentUser) {
        if (STATUS_TODO.equals(task.getStatus()) && STATUS_DONE.equalsIgnoreCase(newStatus)) {
            throw new BusinessRuleException("Workflow Error: Items must move through 'In Progress' before being closed.");
        }

        int hours = (task instanceof Task t) ? t.getEstimatedHours() : 0;

        if (STATUS_DONE.equalsIgnoreCase(newStatus)) {
            releaseCapacity(task, hours);
        } else if (STATUS_REOPENED.equalsIgnoreCase(newStatus)) {
            consumeCapacity(task, hours);
        }
        task.setStatus(newStatus);
    }
    private void releaseCapacity(WorkItem item, int hours) {
        if (item.getAssignee() instanceof TechnicalStaff ts) {
            ts.removeFromWorkload(hours);
        }
    }
    private void consumeCapacity(WorkItem item, int hours) {
        if (item.getAssignee() instanceof TechnicalStaff ts) {
            int currentLoad = calculateActiveLoad(ts.getGlobalId());
            if (currentLoad + hours > 40) {
                throw new BusinessRuleException("Cannot Reopen: Developer is now over-capacity.");
            }
            ts.addToWorkload(hours);
        }
    }
    private int calculateActiveLoad(int userId) {
        return workItemDAO.findItemsByAssignee(userId).stream()
                .filter(w -> !STATUS_DONE.equalsIgnoreCase(w.getStatus()))
                .mapToInt(w -> (w instanceof Task t) ? t.getEstimatedHours() : 8)
                .sum();
    }
    public void assignTaskToDeveloper(int workItemId, int developerId) throws BusinessRuleException {
        WorkItem item = workItemDAO.findById(workItemId);
        User user = userDAO.findById(developerId);
        if (item == null || !(user instanceof Developer assignee)) {
            throw new BusinessRuleException("Invalid Assignment.");
        }
        int hours = (item instanceof Task t) ? t.getEstimatedHours() : 8;
        int activeLoad = calculateActiveLoad(developerId);
        if (activeLoad + hours > 40) {
            throw new BusinessRuleException("Capacity Breach (" + (activeLoad + hours) + "h).");
        }
        item.setAssignee(assignee);
        item.setStatus(STATUS_IN_PROGRESS);
        assignee.addToWorkload(hours);
        workItemDAO.update(item);
    }
}