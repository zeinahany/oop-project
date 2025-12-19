package dao;
import database.AppDataBase;
import entity.user.User;
import java.util.List;
/**
 * Standardized Implementation of IUserDAO.
 * Interacts with the AppDatabase using the system-wide Global ID.
 */
public class UserDAO implements IUserDAO {
    @Override
    public User create(User user) {
        AppDataBase.getUsers().add(user);
        return user;
    }
    @Override
    public User findByUsername(String username) {
        return AppDataBase.getUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }
    @Override
    public User validateLogin(String username, String password) {
        return AppDataBase.getUsers().stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    @Override
    public User findById(int globalId) {
        return AppDataBase.getUsers().stream()
                .filter(u -> u.getGlobalId() == globalId)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<User> findAll() {
        return AppDataBase.getUsers();
    }
    @Override
    public List<User> findUsersByRole(String role) {
        return AppDataBase.getUsers().stream()
                .filter(u -> u.getRole().equalsIgnoreCase(role))
                .toList(); // Simplified Java 16+ syntax
    }
    @Override
    public void update(User entity) {
        // Validation check to ensure the entity exists in our static list
        if (findById(entity.getGlobalId()) == null) {
            System.err.println("User update failed: Global ID " + entity.getGlobalId() + " not found.");
        }
    }
    @Override
    public void delete(int globalId) {
        AppDataBase.getUsers().removeIf(u -> u.getGlobalId() == globalId);
    }
}