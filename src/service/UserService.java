package service;

import dao.IUserDAO;
import database.AppDataBase;
import entity.user.*;
import java.util.List;

public class UserService {
    private final IUserDAO userDAO;
    public UserService(IUserDAO userDAO) {
        this.userDAO = userDAO;
    }
    public User registerUser(String username, String password, String role) {
        // 0. Basic password policy: minimum length
        if (password == null || password.length() < 6) {
            throw new BusinessRuleException("Registration failed: Password must be at least 6 characters.");
        }
        // 1. Check if username exists using the DAO layer (Requirement: Layered Architecture)
        if (userDAO.findByUsername(username) != null) {
            throw new BusinessRuleException("Registration failed: Username already exists.");
        }
        // 2. Generate Dual IDs from the database counters
        int globalId = AppDataBase.getNextGlobalUserId();
        int roleId = AppDataBase.getNextRoleId(role);
        User newUser;
        // 3. Instantiate the correct subclass using the Dual-ID system
        switch (role) {
            case "Developer":
                newUser = new Developer(globalId, roleId, username, password);
                break;
            case "QAengineer":
                newUser = new QAengineer(globalId, roleId, username, password);
                break;
            case "ScrumMaster":
                newUser = new ScrumMaster(globalId, roleId, username, password);
                break;
            case "Stakeholder":
                newUser = new Stakeholder(globalId, roleId, username, password);
                break;
            default:
                throw new BusinessRuleException("Invalid user role specified: " + role);
        }
        // 4. Persist through the DAO layer
        return userDAO.create(newUser);
    }
    public User login(String username, String password) {
        // Use DAO for validation
        User user = userDAO.validateLogin(username, password);

        if (user == null) {
            throw new BusinessRuleException("Login failed: Invalid username or password.");
        }
        // Restore your original logging logic (useful for debugging)
        System.out.println(user.getRole() + " " + user.getGlobalId() + " logged in successfully.");
        return user;
    }
    // Restore helper methods from your original version
    public User getUserById(int id) {
        return userDAO.findById(id);
    }

    public List<User> getUsersByRole(String role) {
        return userDAO.findUsersByRole(role);
    }
}