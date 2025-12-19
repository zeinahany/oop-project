package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import ui.AppContext;
import service.WorkItemService;
import entity.user.User;
import entity.workitem.Epic;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class StakeholderController implements RoleAware {
    @FXML private Label welcomeLabel;
    @FXML private Button createEpicButton;
    @FXML private Button refreshButton;
    @FXML private Button logoutButton;
    @FXML private ListView<String> epicList;
    @FXML private Label messageLabel;
    @FXML private Label progressLabel;

    private User currentUser;
    private final WorkItemService workItemService = AppContext.getWorkItemService();

    @FXML
    public void initialize() {
        createEpicButton.setOnAction(this::onCreateEpic);
        refreshButton.setOnAction(this::onRefresh);
        logoutButton.setOnAction(this::onLogout);
        loadEpics();
    }

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome: " + user.getUsername() + " (" + user.getRole() + ")");
        loadEpics();
    }

    private void onCreateEpic(ActionEvent event) { createEpic(); }
    private void onRefresh(ActionEvent event) { loadEpics(); }
    private void onLogout(ActionEvent event) { logout(); }

    private void createEpic() {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Create Epic");
        dlg.setHeaderText("Enter Epic title (description will be optional)");
        dlg.setContentText("Title:");
        dlg.showAndWait().ifPresent(title -> {
            if (title.trim().isEmpty()) {
                messageLabel.setText("Title required.");
                return;
            }
            try {
                workItemService.createEpic(title, "Created from UI", currentUser);
                messageLabel.setStyle("-fx-text-fill:green;");
                messageLabel.setText("Epic created.");
                loadEpics();
            } catch (Exception ex) {
                messageLabel.setStyle("-fx-text-fill:red;");
                messageLabel.setText(ex.getMessage());
            }
        });
    }

    private void loadEpics() {
        epicList.getItems().clear();
        List<Epic> epics = workItemService.getAllEpics();
        for (Epic e : epics) {
            epicList.getItems().add(e.toString());
        }
        // Update project progress
        if (currentUser != null) {
            double progress = workItemService.getProjectProgressForStakeholder(currentUser.getGlobalId());
            progressLabel.setText(String.format("%.2f%% complete", progress));
        } else {
            progressLabel.setText("N/A");
        }
    }

    private void logout() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            messageLabel.setText("Cannot logout.");
        }
    }
}
