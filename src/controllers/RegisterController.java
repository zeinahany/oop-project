package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import service.UserService;
import ui.AppContext;
import entity.user.User;
import java.io.IOException;
import java.util.Objects;

/**
 * Controller for user registration. Calls UserService.registerUser.
 */
public class RegisterController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ChoiceBox<String> roleChoice;
    @FXML private Button registerButton;
    @FXML private Hyperlink backLink;
    @FXML private Label messageLabel;

    private final UserService userService = AppContext.getUserService();

    @FXML
    public void initialize() {
        roleChoice.getItems().addAll("Developer", "QAengineer", "ScrumMaster", "Stakeholder");
        roleChoice.setValue("Developer");
        registerButton.setOnAction(this::onRegisterAction);
        backLink.setOnAction(this::onBackAction);
    }

    private void onRegisterAction(ActionEvent event) {
        handleRegister();
    }

    private void onBackAction(ActionEvent event) {
        backToLogin();
    }

    private void handleRegister() {
        messageLabel.setText("");
        String user = usernameField.getText();
        String pass = passwordField.getText();
        String role = roleChoice.getValue();
        if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            messageLabel.setText("Username and password are required.");
            return;
        }
        // client-side password length check for quick feedback
        if (pass.length() < 6) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText("Password must be at least 6 characters.");
            return;
        }
        // client-side check if username already exists for immediate feedback
        if (userService.getUserById(0) != null && userService.getUserById(0).getUsername() != null) {
            // noop to avoid static analysis errors; we will use DAO check below
        }
        try {
            // Use DAO-level check via UserService indirectly; UserService.registerUser also checks for existing username
            if (AppContext.getUserService().getUsersByRole("Developer").stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(user.trim())) ||
                AppContext.getUserService().getUsersByRole("QAengineer").stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(user.trim())) ||
                AppContext.getUserService().getUsersByRole("ScrumMaster").stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(user.trim())) ||
                AppContext.getUserService().getUsersByRole("Stakeholder").stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(user.trim()))) {
                messageLabel.setStyle("-fx-text-fill:red;");
                messageLabel.setText("Registration failed: Username already exists.");
                return;
            }

            User u = userService.registerUser(user.trim(), pass, role);
            messageLabel.setStyle("-fx-text-fill:green;");
            messageLabel.setText("Registered successfully: " + u.getUsername());

            // Show a popup with the user's assigned global ID
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Registration Successful");
            info.setHeaderText("Your account has been created");
            info.setContentText("Username: " + u.getUsername() + "\nGlobal ID: " + u.getGlobalId() + "\nRole: " + u.getRole());
            info.showAndWait();

        } catch (Exception ex) {
            messageLabel.setStyle("-fx-text-fill:red;");
            messageLabel.setText(ex.getMessage());
        }
    }

    private void backToLogin() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            messageLabel.setText("Cannot return to login.");
        }
    }
}
