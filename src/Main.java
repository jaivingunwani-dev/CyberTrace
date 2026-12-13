
import model.*;
import service.AuthService;
import service.CaseService;
import service.SuspectService;
import service.AccessControlService;
import service.EvidenceService;
import service.TimelineService;
import service.ReportService;
import service.NotificationService;
import service.AuditService;
import service.CaseNoteService;
import service.WitnessService;
import service.TaskService;
import service.ChainOfCustodyService;
import service.SearchService;
import service.FeedbackService;
import service.AnalyticsService;
import service.ExportService;
import menu.AdminMenu;
import menu.CommonMenu;
import menu.InvestigatorMenu;
import menu.ReporterMenu;
import util.InputHelper;
import db.DatabaseConnection;
import db.CaseDAO;
import db.SuspectDAO;
import db.EvidenceDAO;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        AuthService authService = new AuthService();
        AccessControlService accessService = new AccessControlService();
        TimelineService timelineService = new TimelineService();
        CaseService caseService = new CaseService(timelineService);
        SuspectService suspectService = new SuspectService(
                caseService, timelineService);
        EvidenceService evidenceService = new EvidenceService(
                caseService, timelineService);
        ReportService reportService = new ReportService(
                caseService, suspectService,
                evidenceService, timelineService);

        // ---------- Phase 2 services ----------
        NotificationService notificationService = new NotificationService();
        caseService.setNotificationService(notificationService);

        AuditService auditService = new AuditService();

        CaseNoteService noteService = new CaseNoteService(
                caseService, timelineService);
        WitnessService witnessService = new WitnessService(
                caseService, timelineService);
        TaskService taskService = new TaskService(
                caseService, timelineService, notificationService);
        ChainOfCustodyService custodyService = new ChainOfCustodyService(
                authService, caseService, evidenceService, timelineService);
        SearchService searchService = new SearchService(caseService);
        FeedbackService feedbackService = new FeedbackService(caseService);
        AnalyticsService analyticsService = new AnalyticsService(
                caseService, taskService, feedbackService, auditService);
        ExportService exportService = new ExportService(
                caseService, suspectService, evidenceService);

        // ---------- MySQL (JDBC) ----------
        // Creates the database and tables only if they do not exist, then
        // loads the saved data back into the services' HashMaps.
        if (DatabaseConnection.initialize()) {

            try {
                CaseDAO caseDAO = new CaseDAO();
                SuspectDAO suspectDAO = new SuspectDAO();
                EvidenceDAO evidenceDAO = new EvidenceDAO();

                caseService.useDatabase(caseDAO);
                suspectService.useDatabase(suspectDAO);
                evidenceService.useDatabase(evidenceDAO);
                exportService.useDatabase(caseDAO, suspectDAO, evidenceDAO);

                System.out.println("Connected to MySQL. Loaded "
                        + caseService.getTotalCases() + " case(s), "
                        + suspectService.getTotalSuspects() + " suspect(s), "
                        + evidenceService.getTotalEvidence() + " evidence item(s).");

            } catch (SQLException e) {
                System.out.println("Could not load saved data: " + e.getMessage());
            }
        }

        while (true) {

            System.out.println("\n======================================");
            System.out.println("             CYBERTRACE");
            System.out.println("   Digital Crime Investigation System");
            System.out.println("======================================");

            System.out.println("1. Login");
            System.out.println("2. Register as Reporter");
            System.out.println("3. Exit");

            System.out.print("\nEnter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1:

                    System.out.print("Enter Username: ");
                    String username = sc.nextLine();

                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();

                    User loggedInUser = authService.login(
                            username, password);

                    if (loggedInUser != null) {

                        System.out.println("\nLogin Successful!");
                        auditService.log(username, "LOGIN SUCCESS");

                        System.out.println("Welcome, "
                                + loggedInUser.getFullName());

                        System.out.println("Role: "
                                + loggedInUser.getRole());

                        // ================= ADMIN DASHBOARD =================

                        if (loggedInUser.getRole().equals("ADMIN")) {

                            boolean adminRunning = true;

                            while (adminRunning) {

                                System.out.println("\n===== ADMIN DASHBOARD =====");
                                notificationService.showUnreadNotice(loggedInUser.getUsername());
                                System.out.println("1. Manage Users");
                                System.out.println("2. Manage Cases");
                                System.out.println("3. Manage Investigators");
                                System.out.println("4. Manage Suspects");
                                System.out.println("5. Manage Evidence");
                                System.out.println("6. Reports and Analytics");
                                System.out.println("7. Manage Tasks");
                                System.out.println("8. Manage Witnesses");
                                System.out.println("9. Notifications");
                                System.out.println("10. Change Password");
                                System.out.println("11. Logout");

                                System.out.print("Enter your choice: ");
                                int adminChoice = InputHelper.readInt(sc);

                                switch (adminChoice) {

                                    // Manage Users
                                    case 1:

                                        authService.displayUsers();
                                        break;

                                    // Manage Cases
                                    case 2: {

                                        boolean caseMenuRunning = true;

                                        while (caseMenuRunning) {

                                            System.out.println("\n===== CASE MANAGEMENT =====");
                                            System.out.println("1. View All Cases");
                                            System.out.println("2. Assign Investigator");
                                            System.out.println("3. Set Case Priority");
                                            System.out.println("4. Search and Filter Cases");
                                            System.out.println("5. Case Notes");
                                            System.out.println("6. Back to Admin Dashboard");

                                            System.out.print("Enter your choice: ");
                                            int caseChoice = InputHelper.readInt(sc);

                                            switch (caseChoice) {

                                                case 1:

                                                    caseService.viewAllCases(loggedInUser);
                                                    break;

                                                case 2:

                                                    authService.displayInvestigators();

                                                    System.out.print("\nEnter Case ID: ");
                                                    String caseId = sc.nextLine();

                                                    System.out.print("Enter Investigator Username: ");
                                                    String investigatorUsername = sc.nextLine();

                                                    User investigator = authService.getUserByUsername(
                                                            investigatorUsername);

                                                    caseService.assignInvestigator(
                                                            loggedInUser,
                                                            caseId,
                                                            investigator);

                                                    break;

                                                case 3:

                                                    AdminMenu.setPriority(sc, loggedInUser, caseService);
                                                    break;

                                                case 4:

                                                    CommonMenu.searchMenu(sc, loggedInUser, searchService);
                                                    break;

                                                case 5:

                                                    CommonMenu.notesMenu(sc, loggedInUser, noteService);
                                                    break;

                                                case 6:

                                                    caseMenuRunning = false;
                                                    break;

                                                default:

                                                    System.out.println("Invalid choice!");
                                            }
                                        }

                                        break;
                                    }

                                    // Manage Investigators
                                    case 3: {

                                        boolean investigatorMenuRunning = true;

                                        while (investigatorMenuRunning) {

                                            System.out.println("\n===== INVESTIGATOR MANAGEMENT =====");
                                            System.out.println("1. Register Investigator");
                                            System.out.println("2. View Investigators");
                                            System.out.println("3. Back to Admin Dashboard");

                                            System.out.print("Enter your choice: ");
                                            int investigatorMenuChoice = InputHelper.readInt(sc);

                                            switch (investigatorMenuChoice) {

                                                case 1:

                                                    System.out.println("\n===== INVESTIGATOR REGISTRATION =====");

                                                    System.out.print("Enter Full Name: ");
                                                    String investigatorName = sc.nextLine();

                                                    System.out.print("Create Username: ");
                                                    String newInvestigatorUsername = sc.nextLine();

                                                    System.out.print("Create Password: ");
                                                    String investigatorPassword = sc.nextLine();

                                                    System.out.print("Enter Specialization: ");
                                                    String specialization = sc.nextLine();

                                                    boolean investigatorRegistered = authService.registerInvestigator(
                                                            newInvestigatorUsername,
                                                            investigatorPassword,
                                                            investigatorName,
                                                            specialization);

                                                    if (investigatorRegistered) {
                                                        System.out.println("\nInvestigator Registered Successfully!");
                                                        auditService.log(loggedInUser.getUsername(),
                                                                "INVESTIGATOR REGISTERED: " + newInvestigatorUsername);
                                                    } else {
                                                        System.out.println("\nInvestigator Registration Failed!");
                                                        System.out.println("Check username or password requirements.");
                                                    }

                                                    break;

                                                case 2:

                                                    authService.displayInvestigators();
                                                    break;

                                                case 3:

                                                    investigatorMenuRunning = false;
                                                    break;

                                                default:

                                                    System.out.println("Invalid choice!");
                                            }
                                        }

                                        break;
                                    }
                                    case 4: {

                                        boolean suspectMenuRunning = true;

                                        while (suspectMenuRunning) {

                                            System.out.println("\n===== SUSPECT MANAGEMENT =====");
                                            System.out.println("1. Add Suspect");
                                            System.out.println("2. View All Suspects");
                                            System.out.println("3. View Suspects by Case");
                                            System.out.println("4. Update Suspect Status");
                                            System.out.println("5. Back to Admin Dashboard");

                                            System.out.print("Enter your choice: ");
                                            int suspectChoice = InputHelper.readInt(sc);

                                            switch (suspectChoice) {

                                                case 1:

                                                    System.out.print("Enter Suspect Name: ");
                                                    String suspectName = sc.nextLine();

                                                    System.out.print("Enter Suspect Description: ");
                                                    String suspectDescription = sc.nextLine();

                                                    System.out.print("Enter Related Case ID: ");
                                                    String suspectCaseId = sc.nextLine();

                                                    suspectService.addSuspect(
                                                            loggedInUser,
                                                            suspectName,
                                                            suspectDescription,
                                                            suspectCaseId);

                                                    break;

                                                case 2:

                                                    suspectService.viewAllSuspects(loggedInUser);
                                                    break;

                                                case 3:

                                                    System.out.print("Enter Case ID: ");
                                                    String searchCaseId = sc.nextLine();

                                                    suspectService.viewSuspectsByCase(
                                                            loggedInUser,
                                                            searchCaseId);

                                                    break;

                                                case 4:

                                                    System.out.print("Enter Suspect ID: ");
                                                    String updateSuspectId = sc.nextLine();

                                                    System.out.println("Available Statuses:");
                                                    System.out.println("1. UNDER INVESTIGATION");
                                                    System.out.println("2. CLEARED");
                                                    System.out.println("3. ARRESTED");

                                                    System.out.print("Enter New Status: ");
                                                    String newSuspectStatus = sc.nextLine();

                                                    suspectService.updateSuspectStatus(
                                                            loggedInUser,
                                                            updateSuspectId,
                                                            newSuspectStatus);

                                                    break;

                                                case 5:

                                                    suspectMenuRunning = false;
                                                    break;

                                                default:

                                                    System.out.println("Invalid choice!");
                                            }
                                        }

                                        break;
                                    }

                                    // Manage Evidence
                                    case 5: {

                                        boolean evidenceMenuRunning = true;

                                        while (evidenceMenuRunning) {

                                            System.out.println("\n===== EVIDENCE MANAGEMENT =====");
                                            System.out.println("1. Add Evidence");
                                            System.out.println("2. View All Evidence");
                                            System.out.println("3. View Evidence by Case");
                                            System.out.println("4. Chain of Custody");
                                            System.out.println("5. Back to Admin Dashboard");

                                            System.out.print("Enter your choice: ");
                                            int evidenceChoice = InputHelper.readInt(sc);

                                            switch (evidenceChoice) {

                                                case 1:

                                                    System.out.print("Enter Case ID: ");
                                                    String evidenceCaseId = sc.nextLine();

                                                    System.out.print("Enter Evidence Type (Screenshot, Email, Log File...): ");
                                                    String evidenceType = sc.nextLine();

                                                    System.out.print("Enter Evidence Description: ");
                                                    String evidenceDescription = sc.nextLine();

                                                    evidenceService.addEvidence(
                                                            loggedInUser,
                                                            evidenceCaseId,
                                                            evidenceType,
                                                            evidenceDescription);

                                                    break;

                                                case 2:

                                                    evidenceService.viewAllEvidence(loggedInUser);
                                                    break;

                                                case 3:

                                                    System.out.print("Enter Case ID: ");
                                                    String searchEvidenceCaseId = sc.nextLine();

                                                    evidenceService.viewEvidenceByCase(
                                                            loggedInUser,
                                                            searchEvidenceCaseId);

                                                    break;

                                                case 4:

                                                    CommonMenu.custodyMenu(sc, loggedInUser, custodyService);
                                                    break;

                                                case 5:

                                                    evidenceMenuRunning = false;
                                                    break;

                                                default:

                                                    System.out.println("Invalid choice!");
                                            }
                                        }

                                        break;
                                    }

                                    // Reports and Analytics
                                    case 6: {

                                        boolean reportMenuRunning = true;

                                        while (reportMenuRunning) {

                                            System.out.println("\n===== REPORTS AND ANALYTICS =====");
                                            System.out.println("1. System Summary Report");
                                            System.out.println("2. Full Case Report");
                                            System.out.println("3. View Case Timeline");
                                            System.out.println("4. Analytics Report");
                                            System.out.println("5. Audit Log");
                                            System.out.println("6. Feedback Summary");
                                            System.out.println("7. Export Data (CSV)");
                                            System.out.println("8. Back to Admin Dashboard");

                                            System.out.print("Enter your choice: ");
                                            int reportChoice = InputHelper.readInt(sc);

                                            switch (reportChoice) {

                                                case 1:

                                                    reportService.generateSystemReport(loggedInUser);
                                                    break;

                                                case 2:

                                                    System.out.print("Enter Case ID: ");
                                                    String reportCaseId = sc.nextLine();

                                                    reportService.generateCaseReport(
                                                            loggedInUser,
                                                            reportCaseId);

                                                    break;

                                                case 3:

                                                    System.out.print("Enter Case ID: ");
                                                    String timelineCaseId = sc.nextLine();

                                                    timelineService.viewTimeline(
                                                            loggedInUser,
                                                            timelineCaseId);

                                                    break;

                                                case 4:

                                                    analyticsService.generateAnalytics(loggedInUser);
                                                    break;

                                                case 5:

                                                    auditService.viewAuditLog(loggedInUser);
                                                    break;

                                                case 6:

                                                    feedbackService.viewAllFeedback(loggedInUser);
                                                    break;

                                                case 7:

                                                    AdminMenu.exportMenu(sc, loggedInUser, exportService);
                                                    break;

                                                case 8:

                                                    reportMenuRunning = false;
                                                    break;

                                                default:

                                                    System.out.println("Invalid choice!");
                                            }
                                        }

                                        break;
                                    }

                                    case 7:

                                        AdminMenu.taskMenu(sc, loggedInUser, taskService);
                                        break;

                                    case 8:

                                        CommonMenu.witnessMenu(sc, loggedInUser, witnessService);
                                        break;

                                    case 9:

                                        CommonMenu.notificationsMenu(sc, loggedInUser, notificationService);
                                        break;

                                    case 10:

                                        CommonMenu.changePassword(sc, loggedInUser, authService);
                                        break;

                                    case 11:

                                        auditService.log(loggedInUser.getUsername(), "LOGOUT");
                                        System.out.println("Admin logged out successfully.");
                                        adminRunning = false;
                                        break;

                                    default:

                                        System.out.println("Invalid choice!");
                                }
                            }
                        }

                        // ================= REPORTER DASHBOARD =================

                        else if (loggedInUser.getRole().equals("REPORTER")) {

                            boolean reporterRunning = true;

                            while (reporterRunning) {

                                System.out.println("\n===== REPORTER DASHBOARD =====");
                                notificationService.showUnreadNotice(loggedInUser.getUsername());
                                System.out.println("1. Register New Complaint");
                                System.out.println("2. View My Complaints");
                                System.out.println("3. Track Complaint Status");
                                System.out.println("4. Give Feedback");
                                System.out.println("5. Notifications");
                                System.out.println("6. Change Password");
                                System.out.println("7. Logout");

                                System.out.print("Enter your choice: ");
                                int reporterChoice = InputHelper.readInt(sc);

                                switch (reporterChoice) {

                                    case 1: {

                                        System.out.print("Enter complaint title: ");
                                        String title = sc.nextLine();

                                        System.out.print("Enter complaint description: ");
                                        String description = sc.nextLine();

                                        System.out.print("Enter crime category: ");
                                        String category = sc.nextLine();

                                        caseService.registerCase(
                                                loggedInUser,
                                                title,
                                                description,
                                                category);

                                        break;
                                    }

                                    case 2:

                                        caseService.viewMyCases(loggedInUser);
                                        break;

                                    case 3: {

                                        System.out.print("Enter Case ID: ");
                                        String trackCaseId = sc.nextLine();

                                        caseService.trackComplaint(
                                                loggedInUser,
                                                trackCaseId);

                                        break;
                                    }

                                    case 4:

                                        ReporterMenu.giveFeedback(sc, loggedInUser, feedbackService);
                                        break;

                                    case 5:

                                        CommonMenu.notificationsMenu(sc, loggedInUser, notificationService);
                                        break;

                                    case 6:

                                        CommonMenu.changePassword(sc, loggedInUser, authService);
                                        break;

                                    case 7:

                                        auditService.log(loggedInUser.getUsername(), "LOGOUT");
                                        System.out.println("Reporter logged out successfully.");
                                        reporterRunning = false;
                                        break;

                                    default:

                                        System.out.println("Invalid choice!");
                                }
                            }
                        }

                        // ================= INVESTIGATOR DASHBOARD =================

                        else if (loggedInUser.getRole().equals("INVESTIGATOR")) {

                            boolean investigatorRunning = true;

                            while (investigatorRunning) {

                                System.out.println("\n===== INVESTIGATOR DASHBOARD =====");
                                notificationService.showUnreadNotice(loggedInUser.getUsername());
                                System.out.println("1. View Assigned Cases");
                                System.out.println("2. Update Case Status");
                                System.out.println("3. Manage Suspects");
                                System.out.println("4. Add Digital Evidence");
                                System.out.println("5. View Investigation Timeline");
                                System.out.println("6. Case Notes");
                                System.out.println("7. Manage Witnesses");
                                System.out.println("8. Search My Cases");
                                System.out.println("9. My Tasks");
                                System.out.println("10. Evidence Chain of Custody");
                                System.out.println("11. Notifications");
                                System.out.println("12. Change Password");
                                System.out.println("13. Logout");

                                System.out.print("Enter your choice: ");
                                int investigatorChoice = InputHelper.readInt(sc);

                                switch (investigatorChoice) {

                                    case 1:

                                        caseService.viewAssignedCases(loggedInUser);
                                        break;

                                    case 2: {

                                        System.out.print("Enter Case ID: ");
                                        String caseId = sc.nextLine();

                                        System.out.print("Enter New Status: ");
                                        String newStatus = sc.nextLine();

                                        caseService.updateCaseStatus(
                                                loggedInUser,
                                                caseId,
                                                newStatus);

                                        break;
                                    }

                                    case 3: {

                                        boolean suspectMenuRunning = true;

                                        while (suspectMenuRunning) {

                                            System.out.println("\n===== SUSPECT MANAGEMENT =====");
                                            System.out.println("1. Add Suspect");
                                            System.out.println("2. View All Suspects");
                                            System.out.println("3. View Suspects by Case");
                                            System.out.println("4. Update Suspect Status");
                                            System.out.println("5. Back");

                                            System.out.print("Enter your choice: ");
                                            int suspectChoice = InputHelper.readInt(sc);

                                            switch (suspectChoice) {

                                                case 1:

                                                    System.out.print("Enter Suspect Name: ");
                                                    String suspectName = sc.nextLine();

                                                    System.out.print("Enter Description: ");
                                                    String suspectDescription = sc.nextLine();

                                                    System.out.print("Enter Case ID: ");
                                                    String suspectCaseId = sc.nextLine();

                                                    suspectService.addSuspect(
                                                            loggedInUser,
                                                            suspectName,
                                                            suspectDescription,
                                                            suspectCaseId);

                                                    break;

                                                case 2:

                                                    suspectService.viewAllSuspects(loggedInUser);
                                                    break;

                                                case 3:

                                                    System.out.print("Enter Case ID: ");
                                                    String searchCaseId = sc.nextLine();

                                                    suspectService.viewSuspectsByCase(
                                                            loggedInUser,
                                                            searchCaseId);

                                                    break;

                                                case 4:

                                                    System.out.print("Enter Suspect ID: ");
                                                    String updateSuspectId = sc.nextLine();

                                                    System.out.print("Enter New Status: ");
                                                    String newSuspectStatus = sc.nextLine();

                                                    suspectService.updateSuspectStatus(
                                                            loggedInUser,
                                                            updateSuspectId,
                                                            newSuspectStatus);

                                                    break;

                                                case 5:

                                                    suspectMenuRunning = false;
                                                    break;

                                                default:

                                                    System.out.println("Invalid choice!");
                                            }
                                        }

                                        break;
                                    }
                                    case 4: {

                                        System.out.print("Enter Case ID: ");
                                        String evidenceCaseId = sc.nextLine();

                                        System.out.print("Enter Evidence Type (Screenshot, Email, Log File...): ");
                                        String evidenceType = sc.nextLine();

                                        System.out.print("Enter Evidence Description: ");
                                        String evidenceDescription = sc.nextLine();

                                        evidenceService.addEvidence(
                                                loggedInUser,
                                                evidenceCaseId,
                                                evidenceType,
                                                evidenceDescription);

                                        break;
                                    }

                                    case 5: {

                                        System.out.print("Enter Case ID: ");
                                        String timelineCaseId = sc.nextLine();

                                        timelineService.viewTimeline(
                                                loggedInUser,
                                                timelineCaseId);

                                        break;
                                    }

                                    case 6:

                                        CommonMenu.notesMenu(sc, loggedInUser, noteService);
                                        break;

                                    case 7:

                                        CommonMenu.witnessMenu(sc, loggedInUser, witnessService);
                                        break;

                                    case 8:

                                        CommonMenu.searchMenu(sc, loggedInUser, searchService);
                                        break;

                                    case 9:

                                        InvestigatorMenu.myTasksMenu(sc, loggedInUser, taskService);
                                        break;

                                    case 10:

                                        CommonMenu.custodyMenu(sc, loggedInUser, custodyService);
                                        break;

                                    case 11:

                                        CommonMenu.notificationsMenu(sc, loggedInUser, notificationService);
                                        break;

                                    case 12:

                                        CommonMenu.changePassword(sc, loggedInUser, authService);
                                        break;

                                    case 13:

                                        auditService.log(loggedInUser.getUsername(), "LOGOUT");
                                        System.out.println("Investigator logged out successfully.");
                                        investigatorRunning = false;
                                        break;

                                    default:

                                        System.out.println("Invalid choice!");
                                }
                            }
                        }

                    } else {

                        System.out.println("\nInvalid Username or Password!");
                        auditService.log(username, "LOGIN FAILED");
                    }

                    break;

                // ================= REPORTER REGISTRATION =================

                case 2:

                    System.out.println("\n===== REPORTER REGISTRATION =====");

                    System.out.print("Enter Full Name: ");
                    String fullName = sc.nextLine();

                    System.out.print("Create Username: ");
                    String newUsername = sc.nextLine();

                    System.out.print("Create Password: ");
                    String newPassword = sc.nextLine();

                    boolean registered = authService.registerReporter(
                            newUsername,
                            newPassword,
                            fullName);

                    if (registered) {
                        System.out.println("\nRegistration Successful!");
                        auditService.log(newUsername, "REPORTER REGISTERED");
                        System.out.println("You can now login.");
                    } else {
                        System.out.println("\nRegistration Failed!");
                        System.out.println(
                                "Username may already exist or input is invalid.");
                    }

                    break;

                // ================= EXIT =================

                case 3:

                    System.out.println("\nThank you for using CYBERTRACE!");
                    sc.close();
                    return;

                default:

                    System.out.println("\nInvalid choice! Try again.");
            }
        }
    }
}
