package entity.user;
import java.util.Objects;
public abstract class User {
    private int globalId;
    private int roleId;
    private String username;
    private String password;
    private String role;
    public User(int globalId, int roleId, String username, String password, String role) {
        this.globalId = globalId;
        this.roleId = roleId;
        this.username = username;
        this.password = password;
        this.role = role;
    }
    // --- Getters ---
    public int getGlobalId() { return globalId; }
    public int getRoleId() { return roleId; }
    public int getId() { return globalId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public abstract String displayDashboard();
    @Override
    public String toString() {
        return String.format("[User %d] %s %d: %s", globalId, role, roleId, username);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return globalId == user.globalId;
    }
    @Override
    public int hashCode() {
        return Objects.hash(globalId);
    }
}