package dao;
import entity.sprint.Sprint;
import java.util.List;
import database.AppDataBase;
public class SprintDAO implements ISprintDAO {
    private final List<Sprint> sprints = AppDataBase.getSprints();
    @Override
    public Sprint create(Sprint entity) {
        sprints.add(entity);
        return entity;
    }
    @Override
    public Sprint findById(int id) {
        return sprints.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }
    @Override
    public List<Sprint> findAll() {
        return sprints;
    }
    /**
     * Retrieves the active sprint. In this in-memory implementation,
     * it returns the last element in the list.
     */
    @Override
    public Sprint findActiveSprint() {
        if (sprints.isEmpty()) {
            return null;
        }
        return sprints.get(sprints.size() - 1);
    }
    @Override
    public void update(Sprint entity) {
        // Validation check to ensure the sprint exists in the static database
        if (findById(entity.getId()) == null) {
            System.err.println("Sprint update failed: ID " + entity.getId() + " not found.");
        }
    }

    @Override
    public void delete(int id) {
        sprints.removeIf(s -> s.getId() == id);
    }
}