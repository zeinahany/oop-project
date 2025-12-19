package controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import ui.AppContext;
import service.WorkItemService;
import service.TaskService;
import entity.user.User;
import entity.user.QAengineer;
import entity.user.TechnicalStaff;
import entity.user.Developer;
import entity.user.ScrumMaster;
import entity.workitem.WorkItem;
import entity.workitem.Bug;
import entity.workitem.Story;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TechnicalController implements RoleAware {
    @FXML private Label welcomeLabel;
    @FXML private Button refreshButton;
    @FXML private Button logoutButton;
    @FXML private ListView<String> assignedList;
    @FXML private ChoiceBox<String> statusChoice;
    @FXML private Button updateStatusButton;
    @FXML private Label messageLabel;
    @FXML private ChoiceBox<String> bugSeverityChoice;
    @FXML private Button reportBugButton;
    @SuppressWarnings("unused")
    @FXML private Button testAndCloseButton;
    @FXML private HBox qaControlsBox;

    // New task creation controls
    @FXML private ChoiceBox<String> storyChoice;
    @FXML private TextField taskTitleField;
    @FXML private TextField taskHoursField;
    @FXML private Button createTaskFromStoryButton;
    @FXML private TextField standaloneTaskTitleField;
    @FXML private TextField standaloneTaskHoursField;
    @FXML private Button createStandaloneTaskButton;

    // Section containers added in FXML so we can hide titles/section entirely
    @FXML private VBox storySectionBox;
    @FXML private VBox standaloneSectionBox;

    private User currentUser;
    private final WorkItemService workItemService = AppContext.getWorkItemService();
    private final TaskService taskService = AppContext.getTaskService();

    @FXML
    public void initialize() {
        System.out.println("TechnicalController: initialize called");
        // Only consider these core controls required; other controls (QA, story/task sections) are optional
        StringBuilder missingRequired = new StringBuilder();
        if (statusChoice == null) missingRequired.append("statusChoice ");
        if (refreshButton == null) missingRequired.append("refreshButton ");
        if (logoutButton == null) missingRequired.append("logoutButton ");
        if (assignedList == null) missingRequired.append("assignedList ");
        if (updateStatusButton == null) missingRequired.append("updateStatusButton ");
        if (welcomeLabel == null) missingRequired.append("welcomeLabel ");
        if (messageLabel == null) missingRequired.append("messageLabel ");
        if (missingRequired.length() > 0) {
            String msg = "FXML injection missing for required controls: " + missingRequired.toString();
            System.err.println(msg);
            // Continue defensively; optional controls may be missing when loading role-specific FXMLs.
        }

        try {
            if (statusChoice != null) {
                statusChoice.getItems().addAll(TaskService.STATUS_TODO, TaskService.STATUS_IN_PROGRESS, TaskService.STATUS_READY_FOR_QA, TaskService.STATUS_DONE, TaskService.STATUS_REOPENED);
                statusChoice.setValue(TaskService.STATUS_IN_PROGRESS);
            }
            if (bugSeverityChoice != null) {
                bugSeverityChoice.getItems().addAll("Low","Medium","High");
                bugSeverityChoice.setValue("Medium");
            }
            if (refreshButton != null) refreshButton.setOnAction(this::onRefresh);
            if (logoutButton != null) logoutButton.setOnAction(this::onLogout);
            if (updateStatusButton != null) updateStatusButton.setOnAction(this::onUpdateStatus);
            if (reportBugButton != null) reportBugButton.setOnAction(this::onReportBug);
            if (testAndCloseButton != null) testAndCloseButton.setOnAction(this::onTestAndClose);
            if (createTaskFromStoryButton != null) createTaskFromStoryButton.setOnAction(this::onCreateTaskFromStory);
            if (createStandaloneTaskButton != null) createStandaloneTaskButton.setOnAction(this::onCreateStandaloneTask);

            if (qaControlsBox != null) qaControlsBox.setVisible(false);

            // Try pre-loading stories if storyChoice exists
            if (storyChoice != null) {
                storyChoice.getItems().clear();
                List<Story> stories = workItemService.getAllStories();
                for (Story s : stories) storyChoice.getItems().add(String.format("%d - %s", s.getId(), s.getTitle()));
            }

            // By default hide the whole section containers until we know the role
            if (storySectionBox != null) storySectionBox.setVisible(false);
            if (standaloneSectionBox != null) standaloneSectionBox.setVisible(false);

        } catch (Exception ex) {
            System.err.println("Initialization failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @Override
    public void setCurrentUser(User user) {
        if (user == null) return;
        this.currentUser = user;
        Platform.runLater(() -> {
            if (welcomeLabel != null) welcomeLabel.setText("Welcome: " + user.getUsername() + " (" + user.getRole() + ")");
            boolean isQA = user instanceof QAengineer;
            boolean isDev = user instanceof TechnicalStaff && user instanceof Developer;
            boolean isTS = user instanceof TechnicalStaff;
            boolean isSM = user.getRole() != null && user.getRole().equalsIgnoreCase("ScrumMaster");
            // QA controls only visible to QA
            if (qaControlsBox != null) qaControlsBox.setVisible(isQA);
            if (reportBugButton != null) reportBugButton.setDisable(!isQA);

            // Task creation: Developers (TechnicalStaff) and ScrumMaster can create tasks
            // New rule: Developers can only create standalone tasks; QA cannot create tasks
            boolean canCreateStandalone = isDev || isSM;
            boolean canCreateFromStory = isSM || isDev; // ScrumMaster or Developer can create from story

            // Visible state: only show section containers relevant to the current user's role
            if (canCreateFromStory) {
                if (storySectionBox != null) storySectionBox.setVisible(true);
            } else {
                if (storySectionBox != null) storySectionBox.setVisible(false);
            }

            if (canCreateStandalone) {
                if (standaloneSectionBox != null) standaloneSectionBox.setVisible(true);
            } else {
                if (standaloneSectionBox != null) standaloneSectionBox.setVisible(false);
            }

            // Also set enable/disable on controls within sections for safety
            if (taskTitleField != null) taskTitleField.setDisable(!canCreateStandalone);
            if (taskHoursField != null) taskHoursField.setDisable(!canCreateStandalone);
            if (createTaskFromStoryButton != null) createTaskFromStoryButton.setDisable(!canCreateFromStory);

            if (standaloneTaskTitleField != null) standaloneTaskTitleField.setDisable(!canCreateStandalone);
            if (standaloneTaskHoursField != null) standaloneTaskHoursField.setDisable(!canCreateStandalone);
            if (createStandaloneTaskButton != null) createStandaloneTaskButton.setDisable(!canCreateStandalone);

            loadAssigned();
            loadStoriesForUser();
        });
    }

    private void onRefresh(ActionEvent event) { loadAssigned(); loadStoriesForUser(); }
    private void onLogout(ActionEvent event) { logout(); }
    private void onUpdateStatus(ActionEvent event) { updateStatus(); }
    private void onReportBug(ActionEvent event) { reportBug(); }
    private void onTestAndClose(ActionEvent event) { testAndClose(); }
    private void onCreateTaskFromStory(ActionEvent event) { createTaskFromStory(); }
    private void onCreateStandaloneTask(ActionEvent event) { createStandaloneTask(); }

    private void loadAssigned() {
        if (assignedList != null) assignedList.getItems().clear();
        if (currentUser == null) return;
        if (currentUser instanceof QAengineer) {
            List<WorkItem> items = workItemService.getItemsAssignedToQA(currentUser.getGlobalId());
            for (WorkItem w : items) {
                assignedList.getItems().add(String.format("%d - %s | %s", w.getId(), w.getTitle(), w.getStatus()));
            }
            return;
        }
        List<WorkItem> items = workItemService.getItemsAssignedTo(currentUser.getGlobalId());
        for (WorkItem w : items) {
            assignedList.getItems().add(String.format("%d - %s | %s", w.getId(), w.getTitle(), w.getStatus()));
        }
    }

    private void loadStoriesForUser() {
        if (storyChoice == null) return;
        storyChoice.getItems().clear();
        // Show all stories for selection (ScrumMaster and Developers can choose)
        List<Story> stories = workItemService.getAllStories();
        for (Story s : stories) storyChoice.getItems().add(String.format("%d - %s", s.getId(), s.getTitle()));
    }

    private void updateStatus() {
        String sel = assignedList.getSelectionModel().getSelectedItem();
        if (sel == null) {
            if (messageLabel != null) messageLabel.setText("Select an item first.");
            return;
        }
        int id = Integer.parseInt(sel.split(" - ")[0]);
        String newStatus = statusChoice.getValue();
        try {
            taskService.changeStatus(id, newStatus, currentUser);
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:green;"); messageLabel.setText("Status updated."); }
            loadAssigned();
        } catch (Exception ex) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText(ex.getMessage()); }
        }
    }

    private void reportBug() {
        // Only QA can report a bug
        if (!(currentUser instanceof QAengineer)) {
            if (messageLabel != null) messageLabel.setText("Only QA Engineers can report bugs.");
            return;
        }
        String sel = assignedList.getSelectionModel().getSelectedItem();
        if (sel == null) { if (messageLabel != null) messageLabel.setText("Select an item to report a bug against."); return; }
        int id = Integer.parseInt(sel.split(" - ")[0]);
        // Ensure the item is in 'Ready for QA' state
        WorkItem item = workItemService.getWorkItemById(id);
        if (item == null || !TaskService.STATUS_READY_FOR_QA.equalsIgnoreCase(item.getStatus())) {
            if (messageLabel != null) messageLabel.setText("Item must be 'Ready for QA' to report a bug.");
            return;
        }
        String severity = (bugSeverityChoice != null) ? bugSeverityChoice.getValue() : "Medium";
        try {
            // Create Bug via service; reporter is the current QA
            Bug b = workItemService.createBug("Bug for " + item.getTitle(), "Reported from UI", severity, currentUser);
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:green;"); messageLabel.setText("Bug reported: " + b.getId()); }
            loadAssigned();
        } catch (Exception ex) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText(ex.getMessage()); }
        }
    }

    private void testAndClose() {
        String sel = assignedList.getSelectionModel().getSelectedItem();
        if (sel == null) { if (messageLabel != null) messageLabel.setText("Select an item to test."); return; }
        int id = Integer.parseInt(sel.split(" - ")[0]);
        WorkItem item = workItemService.getWorkItemById(id);
        if (item == null || !TaskService.STATUS_READY_FOR_QA.equalsIgnoreCase(item.getStatus())) {
            if (messageLabel != null) messageLabel.setText("Item must be 'Ready for QA' to test and close.");
            return;
        }
        try {
            taskService.changeStatus(id, TaskService.STATUS_DONE, currentUser);
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:green;"); messageLabel.setText("Item tested and marked Done."); }
            loadAssigned();
        } catch (Exception ex) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText(ex.getMessage()); }
        }
    }

    private void createTaskFromStory() {
        // ScrumMaster or Developer may create tasks from stories
        if (!(currentUser instanceof ScrumMaster) && !(currentUser instanceof Developer)) {
            if (messageLabel != null) messageLabel.setText("Only Scrum Masters or Developers can create tasks from stories.");
            return;
        }
        if (storyChoice == null || taskTitleField == null || taskHoursField == null) { if (messageLabel != null) messageLabel.setText("UI not ready."); return; }
        String sel = storyChoice.getValue();
        if (sel == null) { if (messageLabel != null) messageLabel.setText("Select a story."); return; }
        int storyId = Integer.parseInt(sel.split(" - ")[0]);
        String title = taskTitleField.getText();
        String hoursStr = taskHoursField.getText();
        if (title == null || title.trim().isEmpty() || hoursStr == null || hoursStr.trim().isEmpty()) { if (messageLabel != null) messageLabel.setText("Title and hours required."); return; }
        try {
            int hours = Integer.parseInt(hoursStr.trim());
            workItemService.addTaskToStory(storyId, title.trim(), hours, currentUser);
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:green;"); messageLabel.setText("Task created under story."); }
            taskTitleField.clear(); taskHoursField.clear();
            loadAssigned();
        } catch (NumberFormatException nfe) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText("Hours must be a number."); }
        } catch (Exception ex) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText(ex.getMessage()); }
        }
    }

    private void createStandaloneTask() {
        // Only Developers and ScrumMaster may create standalone tasks
        boolean isDev = currentUser instanceof Developer;
        boolean isSM = currentUser instanceof ScrumMaster;
        if (!(isDev || isSM)) {
            if (messageLabel != null) messageLabel.setText("Only Developers or Scrum Masters can create standalone tasks.");
            return;
        }
        if (standaloneTaskTitleField == null || standaloneTaskHoursField == null) { if (messageLabel != null) messageLabel.setText("UI not ready."); return; }
        String title = standaloneTaskTitleField.getText();
        String hoursStr = standaloneTaskHoursField.getText();
        if (title == null || title.trim().isEmpty() || hoursStr == null || hoursStr.trim().isEmpty()) { if (messageLabel != null) messageLabel.setText("Title and hours required."); return; }
        try {
            int hours = Integer.parseInt(hoursStr.trim());
            workItemService.createTask(title.trim(), "Created from Developer UI", hours, null, currentUser);
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:green;"); messageLabel.setText("Standalone task created."); }
            standaloneTaskTitleField.clear(); standaloneTaskHoursField.clear();
            loadAssigned();
        } catch (NumberFormatException nfe) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText("Hours must be a number."); }
        } catch (Exception ex) {
            if (messageLabel != null) { messageLabel.setStyle("-fx-text-fill:red;"); messageLabel.setText(ex.getMessage()); }
        }
    }

    private void logout() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene current = stage.getScene();
            if (current == null) {
                stage.setScene(new Scene(root));
            } else {
                current.setRoot(root);
            }
            stage.setTitle("Enterprise Agile Task Coordinator - Login");
            stage.show();
        } catch (IOException e) {
            if (messageLabel != null) messageLabel.setText("Cannot logout.");
        }
    }
}
