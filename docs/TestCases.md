# Project Test Cases

This document lists test cases to validate the main functionalities of the Enterprise Agile Task Coordinator project. Each section contains 5–8 test cases with steps, preconditions, inputs, expected results, and notes.

---

## 1) Authentication (Login / Register)

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| AUTH-01 | Successful login (valid user) | User exists in DB with username 'alice' and password 'Password1' | 1. Open app. 2. Enter username `alice`. 3. Enter password `Password1`. 4. Click Login. | username: alice, password: Password1 | Login succeeds; dashboard for `alice` role opens; no error shown. | High |
| AUTH-02 | Login fails (empty fields) | App open on login screen | 1. Click Login with empty username and/or password. | username: "", password: "" | Message shown: "Username and password are required."; no navigation. | High |
| AUTH-03 | Login fails (wrong password) | User `bob` exists with known password | 1. Enter username `bob`. 2. Enter wrong password. 3. Click Login. | username: bob, password: wrongpw | Login blocked; message shows authentication error; no navigation. | High |
| AUTH-04 | Register new user (happy path) | No existing user `newuser` | 1. Open Register from login. 2. Fill valid username, password, role fields. 3. Submit. | username: newuser, password: P@ssw0rd, role: Developer | New user created; registration success message or redirect to login; user can log in. | Medium |
| AUTH-05 | Register validation (missing fields) | Register screen open | 1. Leave required fields blank. 2. Submit. | username: "", password: "" | Validation error shown; user not created. | Medium |
| AUTH-06 | Register duplicate username | User `alice` exists | 1. Attempt to register `alice` again. | username: alice, password: whatever | Registration should fail with informative message "username exists"; no user duplicated. | Medium |
| AUTH-07 | Session persistence on dashboard load | Successful login | 1. Login as known user. 2. Confirm dashboard shows user-specific content. | N/A | Dashboard displays content tied to logged-in user (welcome label shows username/role). | Medium |

---

## 2) Role-based Dashboard & Navigation

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| NAV-01 | ScrumMaster dashboard loads | ScrumMaster user exists | 1. Login as ScrumMaster. | role: ScrumMaster | `scrummaster_dashboard.fxml` loads; welcomeLabel shows username and role; core controls enabled. | High |
| NAV-02 | Developer QA dashboards load | Developer and QA users exist | 1. Login as Developer. 2. Login as QA. | role: Developer / QAengineer | Developer sees developer-specific controls; QA sees QA-specific controls; optional sections hidden where appropriate. | High |
| NAV-03 | Register screen reuses Stage size | On login screen | 1. Resize window to custom size. 2. Click Register. | N/A | Register screen appears without changing Stage width/height. | Medium |
| NAV-04 | Logout returns to login without resize | On any dashboard | 1. Click Logout. | N/A | Login screen appears and Stage size remains unchanged. | Medium |
| NAV-05 | Dashboard fallback (technical simple) | technical_dashboard FXML fails to load | Cause FXML load to fail (simulate missing file). | N/A | Fallback `technical_dashboard_simple.fxml` loads; user can continue. | Low |

---

## 3) Sprint Management

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| SPRINT-01 | Create sprint (happy path) | Logged in as ScrumMaster; valid start/end dates | 1. Open create sprint UI. 2. Enter start and end. 3. Click Create. | start: 2025-01-01, end: 2025-01-14 | Sprint created; success message; sprint appears in sprintList. | High |
| SPRINT-02 | Create sprint validation (missing dates) | Logged in ScrumMaster | 1. Leave dates empty and click Create. | start: null, end: null | Error shown: "Start and End dates are required."; no sprint created. | High |
| SPRINT-03 | Commit sprint with items and staff | At least one epic/story and staff selected | 1. Create sprint. 2. Select items and staff. 3. Click Commit. | selection: itemIds=[1,2], staffIds=[101] | Sprint committed; service persists selections; confirmation message shown. | Medium |
| SPRINT-04 | Prevent overlapping sprints | Existing sprint overlaps new dates | 1. Try to create overlapping sprint dates. | start/end overlap | BusinessRuleException or user message preventing creation. | Medium |
| SPRINT-05 | Sprint list refresh after create | After successful create | 1. Create sprint. 2. Verify sprintList updated. | N/A | New sprint is visible in sprintList; no UI errors. | Low |

---

## 4) Work Item Management (Epic / Story / Task / Bug)

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| WI-01 | Create Epic | Logged in user allowed to create epics (ScrumMaster) | 1. Open epic creation. 2. Enter title/description. 3. Create. | title: "New Epic" | Epic persisted and listed where applicable. | High |
| WI-02 | Create Story under Epic | Epic exists | 1. Select epic in UI. 2. Enter story title. 3. Create story. | epicId: 10, title: "Story A" | Story created and associated with Epic; appears in storySelectList. | High |
| WI-03 | Create Task from Story | Story exists, logged in Developer | 1. Select story. 2. Enter task title and hours. 3. Create. | title: "Implement X", hours: 8 | Task created under story; visible in lists and assigned to creator if appropriate. | High |
| WI-04 | Create Standalone Task | Developer or ScrumMaster | 1. Enter title/hours in Standalone section. 2. Create. | title: "Cleanup", hours: 4 | Standalone task created and visible in assigned/unassigned lists. | Medium |
| WI-05 | Report Bug (QA) | Item in Ready for QA state; logged in QA | 1. Select item Ready for QA. 2. Click Report Bug and choose severity. | severity: High | Bug created; appears in bug lists; QA assignment preserved. | High |
| WI-06 | Validation: hours numeric | Any task creation UI | 1. Enter non-numeric hours. 2. Submit. | hours: "two" | Validation error "Hours must be a number."; task not created. | Medium |
| WI-07 | View work item details | Any item in lists | 1. Select item and open details. | itemId | Details view displays correct fields (id, title, status, assignee). | Low |

---

## 5) Assignment & Workflow (Assign to Developer / QA, Status changes)

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| ASG-01 | Assign Task to Developer | Task exists and developer available | 1. Select an unassigned task. 2. Choose developer. 3. Assign. | developer role-specific id | Task assigned to developer; message shows success; task no longer in unassigned list. | High |
| ASG-02 | Assign Bug to QA | Bug exists unassigned | 1. Select unassigned bug. 2. Choose QA. 3. Assign. | qa role id | Bug assigned to QA; appears in QA's assigned list. | High |
| ASG-03 | Assign Bug to Developer (reassign) | Bug assigned to QA; developer available | 1. Select bug. 2. Assign to developer. | developer id | Bug reassigned to developer; QA assignment removed. | Medium |
| ASG-04 | Change status (in progress → ready for QA) | Task assigned and user allowed | 1. Select assigned task. 2. Change status to "Ready for QA". | status=Ready for QA | Status updated; visible in lists; QA notified if behavior exists. | High |
| ASG-05 | Test & Close (QA) | QA user, item Ready for QA | 1. QA selects item. 2. Test & Close. | N/A | Item marked Done; status updated, visible in assigned lists. | High |
| ASG-06 | Invalid assignment blocked | Selecting invalid role or null | 1. Try to assign without selecting a target. | target: null | Controller shows message "Select a developer/QA"; no changes persisted. | Medium |

---

## 6) Persistence & Service Layer (DAO) Tests

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| DAO-01 | Create & retrieve user | Clean DB or test DB | 1. Create user via UserService/UserDAO. 2. Retrieve by username. | username: testuser | Retrieved user matches saved details (username, role, IDs). | High |
| DAO-02 | Create WorkItem & fetch by id | Test DB | 1. Create a Task/Story/Bug. 2. Fetch by ID. | item fields | Fetched item fields match created values. | High |
| DAO-03 | Sprint persistence | Test DB | 1. Create sprint via SprintService. 2. Query all sprints. | sprint dates | Sprint present in list with correct fields. | Medium |
| DAO-04 | Assignments persisted | Test DB | 1. Assign task to user. 2. Query assignment mapping. | assignment | Assignment is persisted and retrievable. | High |
| DAO-05 | Transaction rollback on error | Create failure scenario | 1. Attempt an action that partially fails (simulate). | invalid input | Service rolls back partial changes; DB remains consistent. | Medium |

---

## 7) UI Stability, Scene Switching & Window Size

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| UI-01 | Login → Dashboard preserves size | Resize Stage to custom dims on login screen | 1. Resize window to 1024x768. 2. Login as any role. | N/A | After dashboard loads Stage keeps same width/height. | High |
| UI-02 | Dashboard → Logout preserves size | On dashboard with custom size | 1. Click Logout. | N/A | Login screen displays; Stage size unchanged. | High |
| UI-03 | Register opens without resize | On login screen resized | 1. Click Register. | N/A | Register appears; Stage size unchanged. | Medium |
| UI-04 | Large content does not force shrink | Load a dashboard with large content | 1. Add many list items to a list. 2. Switch views. | many items | UI should remain usable; Stage size not unexpectedly shrunk. | Low |
| UI-05 | FXML fallback view loads without resizing | Force primary FXML to fail and use fallback | 1. Simulate missing technical FXML. 2. Login as technical role. | N/A | Fallback 'technical_dashboard_simple' loads; Stage size unchanged. | Low |

---

## 8) Edge Cases & Negative Tests

| ID | Title | Preconditions | Steps | Input | Expected Result | Priority |
|---|---|---|---|---|---|---|
| EDGE-01 | Empty DB behaviors | Fresh DB with no users | 1. Start app. 2. Attempt login and lists load. | N/A | App shows no items lists or meaningful messages; registration allowed. | Medium |
| EDGE-02 | Very long strings in fields | UI fields accept strings | 1. Input 5000-char title in work item. 2. Submit. | long string | Either validation prevents it or DB truncates gracefully; UI shows proper error if applicable. | Low |
| EDGE-03 | Concurrency: two users assign same task | Two test sessions | 1. Both sessions attempt to assign same unassigned task. | N/A | One succeeds; the other receives an informative error or stale data message. | Low |
| EDGE-04 | Invalid dates for sprint | Start after end | 1. Enter start=2025-02-01, end=2025-01-01. | invalid dates | Validation error; sprint not created. | High |

---

Notes & How to run

- These test cases are intended to be used with a test DB or a local in-memory DB (if available) to avoid polluting production data.
- For UI checks, manual exploratory testing is valuable; automated UI tests (TestFX / Jemmy) can be added later.
- Prioritize Authentication, Role Dashboards, Sprint Management, Work Item creation, and Assignment workflows for smoke tests.


---

If you want, I can:
- Convert this Markdown into a spreadsheet (XLSX) and add it to `docs/` as `TestCases.xlsx`.
- Generate a small script harness that runs service/DAO unit tests (if unit tests exist or you want example JUnit tests).

Which follow-up would you like?
