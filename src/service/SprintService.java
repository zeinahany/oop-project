package service;
import dao.ISprintDAO;
import dao.IWorkItemDAO;
import dao.IUserDAO;
import database.AppDataBase;
import entity.sprint.Sprint;
import entity.workitem.WorkItem;
import entity.workitem.Task;
import entity.user.User;
import entity.user.TechnicalStaff;
import entity.user.ScrumMaster;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
public class SprintService {
    private final ISprintDAO sprintDAO;
    private final IWorkItemDAO workItemDAO;
    private final IUserDAO userDAO;
    private static final int INDIVIDUAL_MAX_CAPACITY = 40;
    /**
     * Constructor using Dependency Injection for all required DAOs.
     */
    public SprintService(ISprintDAO sprintDAO, IWorkItemDAO workItemDAO, IUserDAO userDAO) {
        this.sprintDAO = sprintDAO;
        this.workItemDAO = workItemDAO;
        this.userDAO = userDAO;
    }
    /**
     * Business Logic: Creates a new Sprint timebox.
     * Rule: Only a Scrum Master can initiate a Sprint.
     */
    public Sprint createSprint(String objective, LocalDate startDate, LocalDate endDate, User creator) {
        if (!(creator instanceof ScrumMaster)) {
            throw new BusinessRuleException("Access Denied: Only a Scrum Master can create Sprints.");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessRuleException("Sprint Creation Error: End date must be after the start date.");
        }
        int newId = AppDataBase.getNextSprintId();
        Sprint newSprint = new Sprint(newId, objective, startDate, endDate);

        return sprintDAO.create(newSprint);
    }
    /**
     * Business Logic: Commits work items and technical staff to a Sprint.
     * Strict Rule: Validates that total work hours do not exceed (Team Size * 40).
     */
    public void commitToSprint(int sprintId, List<Integer> itemIds, List<Integer> staffGlobalIds) {
        Sprint sprint = sprintDAO.findById(sprintId);
        if (sprint == null) {
            throw new BusinessRuleException("Sprint not found.");
        }
        // 1. Resolve and Add Team Members
        for (Integer staffId : staffGlobalIds) {
            User user = userDAO.findById(staffId);
            if (user instanceof TechnicalStaff ts) {
                sprint.addTeamMember(ts);
            } else {
                throw new BusinessRuleException("User " + staffId + " is not Technical Staff and cannot be allocated to a Sprint.");
            }
        }
        // 2. Resolve and Add Work Items
        for (Integer itemId : itemIds) {
            WorkItem item = workItemDAO.findById(itemId);
            if (item != null) {
                sprint.addWorkItem(item);
            }
        }
        // 3. Strict Capacity Validation
        int totalTeamCapacity = sprint.getAssignedTeam().size() * INDIVIDUAL_MAX_CAPACITY;
        int totalCommittedHours = sprint.calculateTotalHours();
        if (totalCommittedHours > totalTeamCapacity) {
            throw new BusinessRuleException("Commitment Failed: Total work (" + totalCommittedHours +
                    "h) exceeds team capacity (" + totalTeamCapacity + "h).");
        }
        sprintDAO.update(sprint);
        System.out.println("Sprint " + sprintId + " updated with " + itemIds.size() + " items.");
    }
    /**
     * Retrieval Logic: Gets a specific sprint by ID.
     */
    public Sprint getSprintById(int sprintId) {
        Sprint sprint = sprintDAO.findById(sprintId);
        if (sprint == null) {
            throw new BusinessRuleException("Sprint ID " + sprintId + " not found.");
        }
        return sprint;
    }
    /**
     * Dashboard Support: Retrieves only the Task objects from a Sprint's committed work.
     */
    public List<Task> getTasksForSprint(int sprintId) {
        Sprint sprint = getSprintById(sprintId);
        return sprint.getCommittedWork().stream()
                .filter(item -> item instanceof Task)
                .map(item -> (Task) item)
                .collect(Collectors.toList());
    }
    // --- UI helper ---
    public List<Sprint> getAllSprints() {
        return sprintDAO.findAll();
    }
}