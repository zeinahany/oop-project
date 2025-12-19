package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import service.UserService;
import entity.user.User;
import ui.AppContext;
import java.io.IOException;
import java.util.Objects;
import java.net.URL;
import java.io.StringWriter;
import java.io.PrintWriter;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import java.lang.reflect.Method;

/**
 * Controller for login screen. Delegates authentication to UserService.
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private Label messageLabel;

    private final UserService userService = AppContext.getUserService();

    @FXML
    public void initialize() {
        loginButton.setOnAction(this::onLoginAction);
        registerLink.setOnAction(this::onRegisterAction);
    }

    private void onLoginAction(ActionEvent event) {
        handleLogin();
    }

    private void onRegisterAction(ActionEvent event) {
        openRegister();
    }

    private void handleLogin() {
        messageLabel.setText("");
        String user = usernameField.getText();
        String pass = passwordField.getText();
        if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            messageLabel.setText("Username and password are required.");
            return;
        }
        try {
            User u = userService.login(user.trim(), pass);
            openDashboardFor(u);
        } catch (Exception ex) {
            messageLabel.setText(ex.getMessage());
        }
    }

    private void openRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/fxml/register.fxml")));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            // Reuse existing Scene when possible to avoid resizing/minimizing the window
            Scene currentScene = stage.getScene();
            if (currentScene == null) {
                stage.setScene(new Scene(root));
            } else {
                currentScene.setRoot(root);
            }
            stage.setTitle("Register - Enterprise Agile Task Coordinator");
            stage.show();
        } catch (IOException e) {
            messageLabel.setText("Cannot open registration screen.");
        }
    }

    private void openDashboardFor(User u) {
        String role = u == null ? "" : u.getRole();
        String fxml;
        // Choose FXML based on role - keep conditions non-overlapping
        if (role != null && (role.equalsIgnoreCase("ScrumMaster") || role.toLowerCase().contains("scrum"))) {
            fxml = "/fxml/scrummaster_dashboard.fxml";
        } else if (role != null && role.equalsIgnoreCase("Stakeholder")) {
            fxml = "/fxml/stakeholder_dashboard.fxml";
        } else if (role != null && (role.equalsIgnoreCase("QAengineer") || role.equalsIgnoreCase("qa"))) {
            fxml = "/fxml/technical_dashboard_qa.fxml";
        } else if (role != null && (role.equalsIgnoreCase("Developer") || role.equalsIgnoreCase("developer"))) {
            // Developer gets the dev-specific technical dashboard
            fxml = "/fxml/technical_dashboard_dev.fxml";
        } else if (role != null && !role.trim().isEmpty()) {
            // fallback to the generic technical dashboard for other roles
            fxml = "/fxml/technical_dashboard.fxml";
        } else {
            messageLabel.setText("Unknown role: " + role);
            return;
        }

        Stage stage = (Stage) usernameField.getScene().getWindow();

        try {
            URL res = getClass().getResource(fxml);
            if (res == null) throw new IOException("FXML resource not found: " + fxml);
            FXMLLoader loader = new FXMLLoader(res);
            Parent root = loader.load();

            // reuse existing Scene if available to preserve stage size
            Scene currentScene = stage.getScene();
            if (currentScene == null) {
                Scene scene = new Scene(root);
                stage.setScene(scene);
            } else {
                currentScene.setRoot(root);
            }
            stage.setTitle("Enterprise Agile Task Coordinator - " + (role.isEmpty() ? "Dashboard" : role + " Dashboard"));
            stage.show();

            // initialize controller with current user after scene is set
            Object controller = loader.getController();
            // Allow controller to programmatically inject nodes if some FX IDs failed to inject (e.g., due to stale compiled FXML)
            if (controller != null) {
                try {
                    Method inject = controller.getClass().getMethod("injectNodes", Parent.class);
                    inject.invoke(controller, root);
                } catch (NoSuchMethodException ignored) {
                    // not all controllers need node injection
                } catch (Exception ie) {
                    System.err.println("Failed to invoke injectNodes on controller: " + ie.getMessage());
                }
            }
            if (controller instanceof RoleAware) {
                try {
                    ((RoleAware) controller).setCurrentUser(u);
                } catch (Exception e) {
                    System.err.println("Failed to set current user on controller: " + e.getMessage());
                }
            } else if (controller != null) {
                // fallback via reflection
                try {
                    Method m = controller.getClass().getMethod("setCurrentUser", User.class);
                    m.invoke(controller, u);
                } catch (NoSuchMethodException nsme) {
                    // ignore
                }
            }

        } catch (Exception ex) {
            // show a helpful error scene with stacktrace so user can continue
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            String trace = sw.toString();
            System.err.println("Failed to load dashboard FXML: " + trace);

            // Try a lightweight fallback for technical users to allow login
            try {
                if (fxml.equals("/fxml/technical_dashboard.fxml") || fxml.contains("technical")) {
                    URL simple = getClass().getResource("/fxml/technical_dashboard_simple.fxml");
                    if (simple != null) {
                        FXMLLoader l2 = new FXMLLoader(simple);
                        Parent r2 = l2.load();
                        Scene currentScene2 = stage.getScene();
                        if (currentScene2 == null) {
                            stage.setScene(new Scene(r2));
                        } else {
                            currentScene2.setRoot(r2);
                        }
                        stage.setTitle("Technical Dashboard (simple)");
                        Object ctrl2 = l2.getController();
                        if (ctrl2 instanceof RoleAware) ((RoleAware) ctrl2).setCurrentUser(u);
                        return;
                    }
                }
            } catch (Exception fallbackEx) {
                fallbackEx.printStackTrace();
            }

            VBox box = new VBox(10);
            box.setStyle("-fx-padding:10;");
            Label lbl = new Label("Failed to open dashboard: " + fxml);
            TextArea ta = new TextArea(trace);
            ta.setEditable(false);
            ta.setWrapText(false);
            VBox.setVgrow(ta, Priority.ALWAYS);
            Button back = new Button("Back to Login");
            back.setOnAction(evt -> {
                try {
                    Parent loginRoot = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
                    Scene currentScene3 = stage.getScene();
                    if (currentScene3 == null) {
                        stage.setScene(new Scene(loginRoot));
                    } else {
                        currentScene3.setRoot(loginRoot);
                    }
                    stage.setTitle("Enterprise Agile Task Coordinator - Login");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            box.getChildren().addAll(lbl, ta, back);
            Scene currentScene4 = stage.getScene();
            if (currentScene4 == null) {
                stage.setScene(new Scene(box, 800, 600));
            } else {
                currentScene4.setRoot(box);
            }
            stage.setTitle("Error - Dashboard Load Failure");
            stage.show();
        }
    }
}

interface RoleAware {
    void setCurrentUser(User user);
}
