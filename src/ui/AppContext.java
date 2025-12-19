package ui;

import dao.IUserDAO;
import dao.IWorkItemDAO;
import dao.ISprintDAO;
import dao.UserDAO;
import dao.WorkItemDAO;
import dao.SprintDAO;
import service.UserService;
import service.WorkItemService;
import service.TaskService;
import service.SprintService;

/**
 * Application-wide context providing shared service singletons to controllers.
 * Keeps controllers free of DAO instantiation logic.
 */
public class AppContext {
    private static final IUserDAO userDAO = new UserDAO();
    private static final IWorkItemDAO workItemDAO = new WorkItemDAO();
    private static final ISprintDAO sprintDAO = new SprintDAO();

    private static final UserService userService = new UserService(userDAO);
    private static final WorkItemService workItemService = new WorkItemService(workItemDAO, userDAO);
    private static final TaskService taskService = new TaskService(workItemDAO, userDAO);
    private static final SprintService sprintService = new SprintService(sprintDAO, workItemDAO, userDAO);

    public static UserService getUserService() { return userService; }
    public static WorkItemService getWorkItemService() { return workItemService; }
    public static TaskService getTaskService() { return taskService; }
    public static SprintService getSprintService() { return sprintService; }
}
