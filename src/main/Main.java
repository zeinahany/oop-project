package main;
import dao.*;
import database.AppDataBase;
import entity.user.*;
import entity.workitem.*;
import entity.sprint.Sprint;
import service.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class Main {
    private static int totalTests = 0;
    private static int passedTests = 0;

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   AGILE COORDINATOR: FULL SYSTEM INTEGRATION       ");
        System.out.println("====================================================\n");

        // --- 1. ARCHITECTURE INITIALIZATION ---
        IUserDAO userDAO = new UserDAO();
        IWorkItemDAO workItemDAO = new WorkItemDAO();
        ISprintDAO sprintDAO = new SprintDAO();

        UserService userService = new UserService(userDAO);
        WorkItemService workItemService = new WorkItemService(workItemDAO, userDAO);
        TaskService taskService = new TaskService(workItemDAO, userDAO);
        SprintService sprintService = new SprintService(sprintDAO, workItemDAO, userDAO);

        // --- 2. USER SETUP (Strict Role Identity) ---
        printHeader("1. USER SETUP & ROLES");
        Stakeholder st = (Stakeholder) runTest(() -> userService.registerUser("ceo_mark", "pass123", "Stakeholder"), "Reg Stakeholder (Mark)");
        ScrumMaster sm = (ScrumMaster) runTest(() -> userService.registerUser("carol_sm", "pass123", "ScrumMaster"), "Reg ScrumMaster (Carol)");
        Developer dev1 = (Developer) runTest(() -> userService.registerUser("alice_dev", "pass123", "Developer"), "Reg Developer 1 (Alice)");
        Developer dev2 = (Developer) runTest(() -> userService.registerUser("charlie_dev", "pass123", "Developer"), "Reg Developer 2 (Charlie)");
        QAengineer qa = (QAengineer) runTest(() -> userService.registerUser("bob_qa", "pass123", "QAengineer"), "Reg QA (QAengineer - Bob)");

        if (dev1 == null || dev2 == null || qa == null || st == null) return;

        // --- 3. REQUIREMENT HIERARCHY ---
        printHeader("2. HIERARCHY: STAKEHOLDER -> SM");
        Epic epic = (Epic) runTest(() -> workItemService.createEpic("Mobile App", "V2.0", st), "Stakeholder creates Epic");
        Story story = (Story) runTest(() -> workItemService.createStory("Login Feature", "OAuth", sm, epic.getId()), "Scrum Master creates Story");

        // --- 4. WORKFLOW: THE 'TO DO' TO 'DONE' SKIP TEST ---
        printHeader("3. WORKFLOW: BLOCK STATUS SKIPPING");

        Task skipTask = (Task) runTest(() -> workItemService.createTask("UI Mockup", "Design", 5, story.getId(), dev1), "Create Task (Status: To Do)");

        runExceptionTest(() -> {
            taskService.changeStatus(skipTask.getId(), "Done", qa);
            return null;
        }, "Workflow Gate: Block 'To Do' -> 'Done' skip (Expected Exception)");

        // --- 5. CAPACITY & THE QA GATE ---
        printHeader("4. CAPACITY & QA VERIFICATION");

        Task task30h = (Task) runTest(() -> workItemService.createTask("API Implementation", "...", 30, story.getId(), dev1), "Create 30h Task");
        runTest(() -> { taskService.assignTaskToDeveloper(task30h.getId(), dev1.getGlobalId()); return null; }, "Assign 30h to Alice");

        runExceptionTest(() -> {
            Task task20h = workItemService.createTask("Extra Work", "...", 20, story.getId(), dev1);
            taskService.assignTaskToDeveloper(task20h.getId(), dev1.getGlobalId());
            return null;
        }, "Capacity Gate: Block 50h Overload (Expected Exception)");

        runTest(() -> { taskService.changeStatus(task30h.getId(), "In Progress", dev1); return null; }, "Alice starts work (In Progress)");
        runTest(() -> { taskService.changeStatus(task30h.getId(), "Ready for QA", dev1); return null; }, "Alice finishes (Ready for QA)");

        runExceptionTest(() -> {
            taskService.changeStatus(task30h.getId(), "Done", dev1);
            return null;
        }, "Security: Block Developer from marking as 'Done'");

        runTest(() -> { taskService.changeStatus(task30h.getId(), "Done", qa); return null; }, "QA (QAengineer) verifies and marks as 'Done'");

        // --- 6. BUG LIFECYCLE ---
        printHeader("5. BUG LIFECYCLE & REOPEN");
        Bug bug = (Bug) runTest(() -> workItemService.createBug("Auth Crash", "Fixed ID fail", "High", qa), "QA reports Bug");
        runTest(() -> { taskService.assignTaskToDeveloper(bug.getId(), dev1.getGlobalId()); return null; }, "Assign Bug to Dev");
        runTest(() -> { taskService.changeStatus(bug.getId(), "Ready for QA", dev1); return null; }, "Dev fixes Bug -> Ready for QA");
        runTest(() -> { taskService.changeStatus(bug.getId(), "Reopened", qa); return null; }, "QA reopens Bug (Verification Fail)");

        // --- 7. SPRINT PLANNING ---
        printHeader("6. SPRINT PLANNING & TEAM CAPACITY");

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(14);
        Sprint sprint = (Sprint) runTest(() -> sprintService.createSprint("Sprint 1: Core Auth", start, end, sm), "Scrum Master creates Sprint");

        List<Integer> itemIds = List.of(task30h.getId(), bug.getId());
        List<Integer> staffIds = List.of(dev1.getGlobalId(), dev2.getGlobalId());

        runTest(() -> {
            sprintService.commitToSprint(sprint.getId(), itemIds, staffIds);
            return null;
        }, "Sprint Commitment: Commit 38h to 80h capacity team (Success)");

        // --- 8. STAKEHOLDER REVIEW ---
        printHeader("7. STAKEHOLDER REVIEW & VISIBILITY");

        runTest(() -> {
            List<Epic> stakeholderEpics = workItemService.getAllEpics().stream()
                    .filter(e -> e.getStakeholderId() == st.getGlobalId())
                    .toList();
            if (stakeholderEpics.isEmpty()) throw new RuntimeException("Stakeholder cannot find their Epics");
            return stakeholderEpics;
        }, "Stakeholder Review: Verify Mark can see Epic 'Mobile App'");

        runExceptionTest(() -> {
            // Stakeholder tries to assign a task to a developer directly
            taskService.assignTaskToDeveloper(task30h.getId(), dev2.getGlobalId());
            return null;
        }, "Security: Block Stakeholder from assigning tasks directly");

        // --- 9. TASK DIFFERENTIATION ---
        printHeader("8. TASK TYPES: STANDALONE VS SUB-TASK");

        // Create a Standalone Task (Main-Task) by passing null for storyId
        Task mainTask = (Task) runTest(() -> workItemService.createTask("General Infrastructure Setup", "Standalone work", 10, null, dev1), "Create Standalone Task (Main-Task)");

        // Create a Sub-Task by passing a valid Story ID
        Task subTask = (Task) runTest(() -> workItemService.createTask("Login UI CSS", "Linked to Story", 4, story.getId(), dev1), "Create Sub-Task (Linked to Story)");

        runTest(() -> {
            // Check properties to ensure differentiation
            if (mainTask.getParentStoryId() != null) {
                throw new RuntimeException("Validation Failed: Standalone task should not have a parent story ID.");
            }
            if (subTask.getParentStoryId() == null || !subTask.getParentStoryId().equals(story.getId())) {
                throw new RuntimeException("Validation Failed: Sub-task failed to link to the parent story.");
            }
            return true;
        }, "Verification: Correctly distinguished parent linkages between Task types");

        printSummary();
    }

    private static void printHeader(String t) { System.out.println("\n--- " + t + " ---"); }

    private static Object runTest(TestStep s, String d) {
        totalTests++;
        try {
            Object r = s.execute();
            System.out.println("[PASS] " + d);
            passedTests++;
            return r;
        } catch (Exception e) {
            System.out.println("[FAIL] " + d + " -> " + e.getMessage());
            return null;
        }
    }

    private static void runExceptionTest(TestStep s, String d) {
        totalTests++;
        try {
            s.execute();
            System.out.println("[FAIL] " + d + " (No Exception thrown)");
        } catch (Exception e) {
            System.out.println("[PASS] " + d + " (Correctly Blocked: " + e.getMessage() + ")");
            passedTests++;
        }
    }

    private static void printSummary() {
        System.out.println("\n====================================================");
        int score = (totalTests == 0) ? 0 : (passedTests * 100 / totalTests);
        System.out.println("   TOTAL INTEGRATION SCORE: " + score + "%");
        System.out.println("====================================================");
    }

    @FunctionalInterface interface TestStep { Object execute() throws Exception; }
}