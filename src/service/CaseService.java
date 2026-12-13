
package service;

import db.CaseDAO;
import model.*;
import util.IdHelper;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class CaseService {

    private HashMap<String, Case> cases;
    private int caseCount;

    private AccessControlService accessService;
    private TimelineService timelineService;
    private NotificationService notificationService;
    private CaseDAO caseDao;

    public CaseService(TimelineService timelineService) {
        cases = new HashMap<>();
        caseCount = 100;
        accessService = new AccessControlService();
        this.timelineService = timelineService;
    }

    // Optional: lets the service send notifications
    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Connects the service to MySQL: loads the cases saved earlier into the
    // HashMap and continues the case IDs after the highest saved one.
    // From now on every change is saved to the database too.
    public void useDatabase(CaseDAO dao) throws SQLException {

        ArrayList<Case> saved = dao.findAll();
        int highest = 99;

        for (Case c : saved) {
            cases.put(c.getCaseId(), c);
            highest = Math.max(highest, IdHelper.numberOf(c.getCaseId()));
        }

        caseCount = highest + 1;
        caseDao = dao;
    }

    // HashMap is already updated, this copies the case into MySQL
    private void saveToDatabase(Case c) {

        if (caseDao == null) {
            return;
        }

        try {
            caseDao.save(c);
        } catch (SQLException e) {
            System.out.println("Warning: could not save case "
                    + c.getCaseId() + " to the database: " + e.getMessage());
        }
    }

    // Register a new cybercrime complaint
    public Case registerCase(User reporter, String title,
                             String description, String category) {

        if (!accessService.hasPermission(reporter, "REGISTER_COMPLAINT")) {
            System.out.println("Access Denied!");
            return null;
        }

        String caseId = "C" + caseCount;
        caseCount++;

        Case newCase = new Case(
                caseId,
                title,
                description,
                category,
                reporter.getUsername()
        );

        cases.put(caseId, newCase);
        saveToDatabase(newCase);

        timelineService.addEntry(caseId, "Complaint registered",
                reporter.getUsername());

        System.out.println("Complaint registered successfully!");
        System.out.println("Your Case ID: " + caseId);

        return newCase;
    }

    // Display all cases (Admin)
    public void viewAllCases(User user) {

        if (!accessService.hasPermission(user, "VIEW_ALL_CASES")) {
            System.out.println("Access Denied!");
            return;
        }

        if (cases.isEmpty()) {
            System.out.println("No cases registered yet.");
            return;
        }

        for (Case c : cases.values()) {
            displayCase(c);
        }
    }

    // Display complaints registered by a Reporter
    public void viewMyCases(User reporter) {

        if (!accessService.hasPermission(reporter, "VIEW_MY_COMPLAINTS")) {
            System.out.println("Access Denied!");
            return;
        }

        boolean found = false;

        for (Case c : cases.values()) {

            if (c.getReporterUsername().equals(reporter.getUsername())) {
                displayCase(c);
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have not registered any complaints.");
        }
    }

    // Assign a case to an Investigator (Admin)
    public boolean assignInvestigator(User admin, String caseId,
                                      User investigator) {

        if (!accessService.hasPermission(admin, "ASSIGN_INVESTIGATOR")) {
            System.out.println("Access Denied!");
            return false;
        }

        if (investigator == null ||
                !investigator.getRole().equals("INVESTIGATOR")) {
            System.out.println("Invalid Investigator!");
            return false;
        }

        Case c = cases.get(caseId);

        if (c == null) {
            System.out.println("Case not found!");
            return false;
        }

        c.setInvestigatorUsername(investigator.getUsername());
        saveToDatabase(c);

        timelineService.addEntry(caseId,
                "Assigned to investigator " + investigator.getUsername(),
                admin.getUsername());

        if (notificationService != null) {
            notificationService.send(investigator.getUsername(),
                    "You have been assigned to case " + caseId);
            notificationService.send(c.getReporterUsername(),
                    "An investigator has been assigned to your case "
                            + caseId);
        }

        System.out.println("Investigator assigned successfully!");
        return true;
    }

    // Display cases assigned to an Investigator
    public void viewAssignedCases(User investigator) {

        if (!accessService.hasPermission(investigator, "VIEW_ASSIGNED_CASES")) {
            System.out.println("Access Denied!");
            return;
        }

        boolean found = false;

        for (Case c : cases.values()) {

            if (c.getInvestigatorUsername().equals(investigator.getUsername())) {
                displayCase(c);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No cases assigned to you.");
        }
    }

    // Update the status of an assigned case
    public boolean updateCaseStatus(User investigator, String caseId,
                                    String newStatus) {

        if (!accessService.hasPermission(investigator, "UPDATE_CASE_STATUS")) {
            System.out.println("Access Denied!");
            return false;
        }

        Case c = cases.get(caseId);

        if (c == null) {
            System.out.println("Case not found!");
            return false;
        }

        if (!c.getInvestigatorUsername().equals(investigator.getUsername())) {
            System.out.println("This case is not assigned to you!");
            return false;
        }

        if (!newStatus.equalsIgnoreCase("PENDING")
                && !newStatus.equalsIgnoreCase("UNDER INVESTIGATION")
                && !newStatus.equalsIgnoreCase("RESOLVED")
                && !newStatus.equalsIgnoreCase("CLOSED")) {

            System.out.println("Invalid case status!");
            return false;
        }

        String oldStatus = c.getStatus();

        c.setStatus(newStatus.toUpperCase());
        saveToDatabase(c);

        timelineService.addEntry(caseId,
                "Status changed from " + oldStatus + " to "
                        + newStatus.toUpperCase(),
                investigator.getUsername());

        if (notificationService != null) {
            notificationService.send(c.getReporterUsername(),
                    "Status of your case " + caseId + " changed to "
                            + newStatus.toUpperCase());
        }

        System.out.println("Case status updated successfully!");
        return true;
    }

    // Admin sets how urgent a case is
    public boolean setPriority(User admin, String caseId,
                               String priorityText) {

        if (!accessService.hasPermission(admin, "SET_PRIORITY")) {
            System.out.println("Access Denied!");
            return false;
        }

        Case c = cases.get(caseId);

        if (c == null) {
            System.out.println("Case not found!");
            return false;
        }

        Priority priority = Priority.fromString(priorityText);

        if (priority == null) {
            System.out.println("Invalid priority! Use LOW, MEDIUM, "
                    + "HIGH or CRITICAL.");
            return false;
        }

        c.setPriority(priority.name());
        saveToDatabase(c);

        timelineService.addEntry(caseId,
                "Priority set to " + priority.name(),
                admin.getUsername());

        if (notificationService != null
                && !c.getInvestigatorUsername().equals("NOT ASSIGNED")) {
            notificationService.send(c.getInvestigatorUsername(),
                    "Case " + caseId + " priority is now "
                            + priority.name());
        }

        System.out.println("Case priority updated successfully!");
        return true;
    }

    // Admin can access every case, an investigator only his own cases
    public boolean canAccessCase(User user, Case c) {

        if (user == null || c == null) {
            return false;
        }

        if (user.getRole().equals("ADMIN")) {
            return true;
        }

        if (user.getRole().equals("INVESTIGATOR")) {
            return c.getInvestigatorUsername().equals(user.getUsername());
        }

        return false;
    }

    // Used by SearchService, AnalyticsService and ExportService
    public ArrayList<Case> getAllCases() {
        return new ArrayList<>(cases.values());
    }

    // Let a Reporter track the status of his own complaint
    public void trackComplaint(User reporter, String caseId) {

        if (!accessService.hasPermission(reporter, "TRACK_COMPLAINT")) {
            System.out.println("Access Denied!");
            return;
        }

        Case c = cases.get(caseId);

        if (c == null
                || !c.getReporterUsername().equals(reporter.getUsername())) {
            System.out.println("No complaint found with this Case ID.");
            return;
        }

        System.out.println("\n===== COMPLAINT STATUS =====");
        System.out.println("Case ID: " + c.getCaseId());
        System.out.println("Title: " + c.getTitle());
        System.out.println("Status: " + c.getStatus());
        System.out.println("Investigator: " + c.getInvestigatorUsername());
    }

    // Find a case using its ID (used by the other services)
    public Case getCaseById(String caseId) {
        return cases.get(caseId);
    }

    // Counting methods (used by ReportService)
    public int getTotalCases() {
        return cases.size();
    }

    public int countByStatus(String status) {

        int count = 0;

        for (Case c : cases.values()) {
            if (c.getStatus().equals(status)) {
                count++;
            }
        }

        return count;
    }

    public int countUnassigned() {

        int count = 0;

        for (Case c : cases.values()) {
            if (c.getInvestigatorUsername().equals("NOT ASSIGNED")) {
                count++;
            }
        }

        return count;
    }

    // Common method to display case details
    public void displayCase(Case c) {

        System.out.println("\n------------------------------");
        System.out.println("Case ID: " + c.getCaseId());
        System.out.println("Title: " + c.getTitle());
        System.out.println("Description: " + c.getDescription());
        System.out.println("Category: " + c.getCategory());
        System.out.println("Status: " + c.getStatus());
        System.out.println("Priority: " + c.getPriority());
        System.out.println("Reporter: " + c.getReporterUsername());
        System.out.println("Investigator: " + c.getInvestigatorUsername());
        System.out.println("------------------------------");
    }
}
