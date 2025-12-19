package controllers;

import database.AppDataBase;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import ui.AppContext;
import service.SprintService;
import service.WorkItemService;
import service.TaskService;
import service.BusinessRuleException;
import entity.user.User;
import entity.user.Developer;
import entity.workitem.WorkItem;
import entity.workitem.Bug;
import entity.workitem.Epic;
import entity.workitem.Story;
import entity.sprint.Sprint;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ScrumMasterController implements RoleAware {
    @FXML private Label welcomeLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button createSprintButton;
    @FXML private Button assignTaskButton;
    @FXML private Button assignBugButton;
    @FXML private Button assignBugToDevButton;
    @FXML private Button refreshButton;
    @FXML private Button logoutButton;
    @FXML private ListView<String> sprintList;
    @FXML private ListView<String> unassignedTasksList;
    @FXML private ListView<String> unassignedBugsList;
    @FXML private TextArea sprintObjective;
    @FXML private ListView<String> devSelectList;
    @FXML private ListView<String> qaSelectList;
    @FXML private ListView<String> epicSelectList;
    @FXML private ListView<String> storySelectList;
    @FXML private Button commitSprintButton;
    @FXML private ChoiceBox<String> assignDevChoice;
    @FXML private ChoiceBox<String> assignQaChoice;
    @FXML private ChoiceBox<String> assignBugToDevChoice;
    @FXML private ChoiceBox<String> assignQaChoice2; // matches fx:id in FXML for bug QA assignment
    @FXML private Label messageLabel;

    // New controls
    @FXML private ChoiceBox<String> epicChoice;
    @FXML private TextField storyTitleField;
    @FXML private Button createStoryButton;
    @FXML private TextField standaloneTaskTitle;
    @FXML private TextField standaloneTaskHours;
    @FXML private Button createStandaloneTaskButton;
    @FXML private ListView<String> tasksReadyForQaList;
    @FXML private Button assignTaskToQaButton;

    private User currentUser;
    private final SprintService sprintService = AppContext.getSprintService();
    private final WorkItemService workItemService = AppContext.getWorkItemService();
    private final TaskService taskService = AppContext.getTaskService();

    @FXML
    public void initialize() {
        // Debug: verify injections
        System.out.println("ScrumMasterController.initialize() called");
        // Only consider a small set of controls required. Others (lists, optional sections) may be absent
        StringBuilder missingRequired = new StringBuilder();
        if (welcomeLabel == null) missingRequired.append("welcomeLabel ");
        if (refreshButton == null) missingRequired.append("refreshButton ");
        if (logoutButton == null) missingRequired.append("logoutButton ");
        if (messageLabel == null) missingRequired.append("messageLabel ");
        if (missingRequired.length() > 0) {
            // Log non-blocking warning — do not show an Alert which blocks UI loading when optional nodes are missing
            System.err.println("ScrumMasterController: missing required FXML controls: " + missingRequired.toString());
        }

        try {
            if (createSprintButton != null) createSprintButton.setOnAction(this::onCreateSprint);
            if (assignTaskButton != null) assignTaskButton.setOnAction(this::onAssignTask);
            if (assignBugButton != null) assignBugButton.setOnAction(this::onAssignBug);
            if (assignBugToDevButton != null) assignBugToDevButton.setOnAction(this::onAssignBugToDev);
            if (refreshButton != null) refreshButton.setOnAction(this::onRefresh);
            if (logoutButton != null) logoutButton.setOnAction(this::onLogout);
            if (createStoryButton != null) createStoryButton.setOnAction(this::onCreateStory);
            if (createStandaloneTaskButton != null) createStandaloneTaskButton.setOnAction(this::onCreateStandaloneTask);
            if (assignTaskToQaButton != null) assignTaskToQaButton.setOnAction(this::onAssignTaskToQa);
            if (commitSprintButton != null) commitSprintButton.setOnAction(this::onCommitSprint);
            loadAll();
        } catch (Exception ex) {
            // Log the error instead of printing stack trace to avoid noisy console output during UI init
            System.err.println("ScrumMasterController initialization error: " + ex.getMessage());
            Alert a = new Alert(Alert.AlertType.ERROR, "Initialization error: " + ex.getMessage());
            a.setHeaderText("Controller Initialization Failed");
            a.showAndWait();
        }
    }

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (welcomeLabel != null) welcomeLabel.setText("Welcome: " + user.getUsername() + " (" + user.getRole() + ")");
        loadAll();
    }

    // Called by the loader after scene is set to allow programmatic lookup of nodes
    public void injectNodes(javafx.scene.Parent root) {
        try {
            if (sprintList == null) {
                javafx.scene.Node n = root.lookup("#sprintList");
                if (n instanceof ListView) sprintList = (ListView<String>) n;
            }
            // (optional) other fallbacks could be added here if needed
        } catch (Exception e) {
            System.err.println("ScrumMasterController.injectNodes failed: " + e.getMessage());
        }
    }

    private void onCreateSprint(ActionEvent event) { createSprint(); }
    private void onAssignTask(ActionEvent event) { assignTask(); }
    private void onAssignBug(ActionEvent event) { assignBug(); }
    private void onAssignBugToDev(ActionEvent event) { assignBugToDev(); }
    private void onRefresh(ActionEvent event) { loadAll(); }
    private void onLogout(ActionEvent event) { logout(); }
    private void onCreateStory(ActionEvent event) { createStory(); }
    private void onCreateStandaloneTask(ActionEvent event) { createStandaloneTask(); }
    private void onAssignTaskToQa(ActionEvent event) { assignTaskToQa(); }
    private void onCommitSprint(ActionEvent event) { commitSprint(); }

    private void createSprint() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start == null || end == null) {
            if (messageLabel != null) messageLabel.setText("Start and End dates are required.");
            return;
        }
        try {
            sprintService.createSprint("Created via UI", start, end, currentUser);
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:green;"); messageLabel.setText("Sprint created."); }
            loadAll();
        } catch (Exception ex) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText(ex.getMessage()); }
        }
    }

    private void createStory() {
        if (epicChoice == null || storyTitleField == null) { messageLabel.setText("UI not ready."); return; }
        String epicSel = epicChoice.getValue();
        if (epicSel == null || epicSel.isEmpty()) { messageLabel.setText("Select an epic."); return; }
        int epicId = Integer.parseInt(epicSel.split(" - ")[0]);
        String title = storyTitleField.getText();
        if (title == null || title.trim().isEmpty()) { messageLabel.setText("Story title required."); return; }
        try {
            workItemService.addStoryToEpic(epicId, title.trim(), currentUser);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Story created.");
            storyTitleField.clear();
            loadAll();
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void createStandaloneTask() {
        if (standaloneTaskTitle == null || standaloneTaskHours == null) { messageLabel.setText("UI not ready."); return; }
        String title = standaloneTaskTitle.getText();
        String hoursStr = standaloneTaskHours.getText();
        if (title == null || title.trim().isEmpty() || hoursStr == null || hoursStr.trim().isEmpty()) { messageLabel.setText("Title and hours required."); return; }
        try {
            int hours = Integer.parseInt(hoursStr.trim());
            workItemService.createTask(title.trim(), "Created from ScrumMaster UI", hours, null, currentUser);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Standalone task created.");
            standaloneTaskTitle.clear(); standaloneTaskHours.clear();
            loadAll();
        } catch (NumberFormatException nfe) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText("Hours must be a number.");
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void assignTask() {
        if (unassignedTasksList == null || assignDevChoice == null) { messageLabel.setText("UI not ready."); return; }
        String sel = unassignedTasksList.getSelectionModel().getSelectedItem();
        if (sel == null) { messageLabel.setText("Select a task first."); return; }
        int id = Integer.parseInt(sel.split(" - ")[0]);
        String devSel = assignDevChoice.getValue();
        if (devSel == null) { messageLabel.setText("Select a developer."); return; }
        int roleSpecificId = Integer.parseInt(devSel.split(" - ")[0]);
        try {
            int globalDevId = mapRoleIdToGlobalId("Developer", roleSpecificId);
            taskService.assignTaskToDeveloper(id, globalDevId);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Task assigned to developer " + globalDevId);
            loadAll();
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void assignBug() {
        if (unassignedBugsList == null || assignQaChoice == null) { messageLabel.setText("UI not ready."); return; }
        String sel = unassignedBugsList.getSelectionModel().getSelectedItem();
        if (sel == null) { messageLabel.setText("Select a bug first."); return; }
        int id = Integer.parseInt(sel.split(" - ")[0]);
        String qaSel = assignQaChoice.getValue();
        if (qaSel == null) { messageLabel.setText("Select a QA."); return; }
        int roleSpecificId = Integer.parseInt(qaSel.split(" - ")[0]);
        try {
            int globalQaId = mapRoleIdToGlobalId("QAengineer", roleSpecificId);
            workItemService.assignBugToQA(id, globalQaId);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Bug assigned to QA " + globalQaId);
            loadAll();
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void assignBugToDev() {
        if (unassignedBugsList == null || assignBugToDevChoice == null) { messageLabel.setText("UI not ready."); return; }
        String sel = unassignedBugsList.getSelectionModel().getSelectedItem();
        if (sel == null) { messageLabel.setText("Select a bug first."); return; }
        int id = Integer.parseInt(sel.split(" - ")[0]);
        String devSel = assignBugToDevChoice.getValue();
        if (devSel == null) { messageLabel.setText("Select a developer."); return; }
        int roleSpecificId = Integer.parseInt(devSel.split(" - ")[0]);
        try {
            int globalDevId = mapRoleIdToGlobalId("Developer", roleSpecificId);
            taskService.assignTaskToDeveloper(id, globalDevId); // treats bug as 8h
            AppDataBase.removeQaAssignmentForBug(id);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Bug assigned to developer " + globalDevId);
            loadAll();
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void assignTaskToQa() {
        if (tasksReadyForQaList == null || assignQaChoice == null) { messageLabel.setText("UI not ready."); return; }
        String sel = tasksReadyForQaList.getSelectionModel().getSelectedItem();
        if (sel == null) { messageLabel.setText("Select a task first."); return; }
        int workItemId = Integer.parseInt(sel.split(" - ")[0]);
        String qaSel = assignQaChoice.getValue();
        if (qaSel == null) { messageLabel.setText("Select a QA."); return; }
        int roleSpecificId = Integer.parseInt(qaSel.split(" - ")[0]);
        try {
            int qaGlobalId = mapRoleIdToGlobalId("QAengineer", roleSpecificId);
            workItemService.assignTaskToQa(workItemId, qaGlobalId);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Task " + workItemId + " assigned to QA " + qaGlobalId);
            loadAll();
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void commitSprint() {
        if (startDatePicker == null || endDatePicker == null || sprintObjective == null) { messageLabel.setText("Sprint UI not ready."); return; }
        try {
            LocalDate start = startDatePicker.getValue();
            LocalDate end = endDatePicker.getValue();
            if (start == null || end == null) { messageLabel.setText("Start and End dates required."); return; }
            String obj = sprintObjective.getText();
            if (obj == null || obj.trim().isEmpty()) { messageLabel.setText("Sprint objective required."); return; }
            // Create sprint
            Sprint sprint = sprintService.createSprint(obj.trim(), start, end, currentUser);
            // Collect selected work item IDs from epic/story lists
            List<Integer> itemIds = new java.util.ArrayList<>();
            if (epicSelectList != null) {
                for (String s : epicSelectList.getSelectionModel().getSelectedItems()) itemIds.add(Integer.parseInt(s.split(" - ")[0]));
            }
            if (storySelectList != null) {
                for (String s : storySelectList.getSelectionModel().getSelectedItems()) itemIds.add(Integer.parseInt(s.split(" - ")[0]));
            }
            // Collect staff global IDs from dev/qa select lists
            List<Integer> staffIds = new java.util.ArrayList<>();
            if (devSelectList != null) {
                for (String s : devSelectList.getSelectionModel().getSelectedItems()) staffIds.add(Integer.parseInt(s.split(" - ")[0]));
            }
            if (qaSelectList != null) {
                for (String s : qaSelectList.getSelectionModel().getSelectedItems()) staffIds.add(Integer.parseInt(s.split(" - ")[0]));
            }
            // Commit selections to sprint
            sprintService.commitToSprint(sprint.getId(), itemIds, staffIds);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Sprint created and committed.");
            loadAll();
        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private int mapRoleIdToGlobalId(String role, int roleId) {
        List<User> users = workItemService.getUsersByRole(role);
        for (User u : users) {
            if (u.getRoleId() == roleId) return u.getGlobalId();
        }
        throw new BusinessRuleException("No user found with role-specific ID " + roleId + " for role " + role);
    }

    private void loadAll() {
        if (sprintList != null) sprintList.getItems().clear();
        if (unassignedTasksList != null) unassignedTasksList.getItems().clear();
        if (tasksReadyForQaList != null) tasksReadyForQaList.getItems().clear();
        if (unassignedBugsList != null) unassignedBugsList.getItems().clear();
        if (assignDevChoice != null) assignDevChoice.getItems().clear();
        if (assignQaChoice != null) assignQaChoice.getItems().clear();
        if (assignBugToDevChoice != null) assignBugToDevChoice.getItems().clear();
        if (epicChoice != null) epicChoice.getItems().clear();

        List<Sprint> sprints = sprintService.getAllSprints();
        if (sprintList != null) {
            for (Sprint s : sprints) sprintList.getItems().add(s.toString() + " | " + s.getStartDate() + " - " + s.getEndDate());
        }

        List<WorkItem> unassignedTasks = workItemService.getUnassignedTasks();
        if (unassignedTasksList != null) {
            for (WorkItem w : unassignedTasks) unassignedTasksList.getItems().add(String.format("%d - %s | %s", w.getId(), w.getTitle(), w.getWorkItemType()));
        }

        // Populate tasks ready for QA
        List<WorkItem> readyForQa = workItemService.getTasksReadyForQA();
        if (tasksReadyForQaList != null) {
            for (WorkItem w : readyForQa) tasksReadyForQaList.getItems().add(String.format("%d - %s | %s", w.getId(), w.getTitle(), w.getStatus()));
        }

        List<Bug> unassignedBugs = workItemService.getUnassignedBugs();
        if (unassignedBugsList != null) {
            for (Bug b : unassignedBugs) unassignedBugsList.getItems().add(String.format("%d - %s | %s", b.getId(), b.getTitle(), b.getSeverity()));
        }

        // Populate developer choice with "roleId - username - load"
        List<User> devs = workItemService.getUsersByRole("Developer");
        if (assignDevChoice != null || assignBugToDevChoice != null) {
            for (User u : devs) {
                Developer d = (Developer) u;
                String s = String.format("%d - %s - %dh", d.getRoleId(), d.getUsername(), d.getCurrentWorkloadHours());
                if (assignDevChoice != null) assignDevChoice.getItems().add(s);
                if (assignBugToDevChoice != null) assignBugToDevChoice.getItems().add(s);
            }
        }

        // Populate QA choice with "roleId - username"
        List<User> qas = workItemService.getUsersByRole("QAengineer");
        if (assignQaChoice != null) {
            for (User u : qas) {
                assignQaChoice.getItems().add(String.format("%d - %s", u.getRoleId(), u.getUsername()));
            }
        }
        // Populate the second QA choice used for bug assignment (assignQaChoice2)
        try {
            javafx.scene.control.ChoiceBox<String> assignQaChoice2Node = null;
            // assignQaChoice2 may be null if not injected; try lookup via scene root if required in injectNodes
            if (assignQaChoice2 != null) {
                assignQaChoice2Node = assignQaChoice2;
            }
            if (assignQaChoice2Node != null) {
                assignQaChoice2Node.getItems().clear();
                for (User u : qas) assignQaChoice2Node.getItems().add(String.format("%d - %s", u.getRoleId(), u.getUsername()));
                if (!assignQaChoice2Node.getItems().isEmpty() && assignQaChoice2Node.getValue() == null) assignQaChoice2Node.setValue(assignQaChoice2Node.getItems().get(0));
            }
        } catch (Exception ignored) { }

        // Populate developer and QA select lists (multi-select)
        if (devSelectList != null) devSelectList.getItems().clear();
        if (qaSelectList != null) qaSelectList.getItems().clear();
        List<User> devs2 = workItemService.getUsersByRole("Developer");
        for (User u : devs2) { devSelectList.getItems().add(String.format("%d - %s", u.getGlobalId(), u.getUsername())); }
        for (User u : qas) { if (qaSelectList != null) qaSelectList.getItems().add(String.format("%d - %s", u.getGlobalId(), u.getUsername())); }

        // Populate epicSelectList and storySelectList (allow selection of items to commit)
        if (epicSelectList != null) epicSelectList.getItems().clear();
        List<Epic> epics = workItemService.getAllEpics();
        for (Epic e : epics) epicSelectList.getItems().add(String.format("%d - %s", e.getId(), e.getTitle()));
        // Ensure the epic ChoiceBox (used when creating Stories) is also populated
        if (epicChoice != null) {
            epicChoice.getItems().clear();
            for (Epic e : epics) {
                epicChoice.getItems().add(String.format("%d - %s", e.getId(), e.getTitle()));
            }
            // Optional: set a sensible default selection when available
            if (!epicChoice.getItems().isEmpty() && epicChoice.getValue() == null) {
                epicChoice.setValue(epicChoice.getItems().get(0));
            }
        }
        if (storySelectList != null) storySelectList.getItems().clear();
        List<Story> stories = workItemService.getAllStories();
        for (Story s : stories) storySelectList.getItems().add(String.format("%d - %s", s.getId(), s.getTitle()));

        // Show capacity summary for developers (simple inline info in messageLabel area as well)
        String capacityInfo = devs.stream()
                .map(u -> {
                    Developer d = (Developer) u;
                    return String.format("Dev %d (%s): %dh/40h", d.getGlobalId(), d.getUsername(), d.getCurrentWorkloadHours());
                }).reduce((a,b)->a+"; "+b).orElse("No developers");
        if (messageLabel != null) messageLabel.setText(capacityInfo);
    }

    private void logout() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            // Reuse existing Scene to preserve window size
            Scene current = stage.getScene();
            if (current == null) {
                stage.setScene(new Scene(root));
            } else {
                current.setRoot(root);
            }
            stage.show();
        } catch (IOException e) {
            messageLabel.setText("Cannot logout.");
        }
    }
}
