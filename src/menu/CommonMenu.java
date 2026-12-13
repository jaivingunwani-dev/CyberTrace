package menu;

import model.User;
import service.*;
import util.InputHelper;
import java.util.Scanner;

// Menus that are shared by more than one role
public class CommonMenu {

    // ================= NOTIFICATIONS =================
    public static void notificationsMenu(Scanner sc, User user,
                                         NotificationService notificationService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== NOTIFICATIONS =====");
            System.out.println("1. View My Notifications");
            System.out.println("2. Mark All as Read");
            System.out.println("3. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1:
                    notificationService.viewMyNotifications(user);
                    break;

                case 2:
                    notificationService.markAllRead(user);
                    break;

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= CHANGE PASSWORD =================
    public static void changePassword(Scanner sc, User user,
                                      AuthService authService) {

        System.out.println("\n===== CHANGE PASSWORD =====");

        System.out.print("Enter Current Password: ");
        String oldPassword = sc.nextLine();

        System.out.print("Enter New Password: ");
        String newPassword = sc.nextLine();

        System.out.print("Confirm New Password: ");
        String confirmPassword = sc.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Passwords do not match!");
            return;
        }

        if (authService.changePassword(user, oldPassword, newPassword)) {
            System.out.println("Password changed successfully!");
        } else {
            System.out.println("Password change failed!");
            System.out.println("Check your current password. The new "
                    + "password must be different and at least 8 characters.");
        }
    }

    // ================= CASE NOTES =================
    public static void notesMenu(Scanner sc, User user,
                                 CaseNoteService noteService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== CASE NOTES =====");
            System.out.println("1. Add Note");
            System.out.println("2. View Notes by Case");
            System.out.println("3. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1: {

                    System.out.print("Enter Case ID: ");
                    String caseId = sc.nextLine();

                    System.out.print("Enter Note: ");
                    String text = sc.nextLine();

                    noteService.addNote(user, caseId, text);
                    break;
                }

                case 2: {

                    System.out.print("Enter Case ID: ");
                    String caseId = sc.nextLine();

                    noteService.viewNotesByCase(user, caseId);
                    break;
                }

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= WITNESSES =================
    public static void witnessMenu(Scanner sc, User user,
                                   WitnessService witnessService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== WITNESS MANAGEMENT =====");
            System.out.println("1. Add Witness");
            System.out.println("2. View All Witnesses");
            System.out.println("3. View Witnesses by Case");
            System.out.println("4. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1: {

                    System.out.print("Enter Witness Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Contact (phone or email): ");
                    String contact = sc.nextLine();

                    System.out.print("Enter Statement: ");
                    String statement = sc.nextLine();

                    System.out.print("Enter Case ID: ");
                    String caseId = sc.nextLine();

                    witnessService.addWitness(
                            user, name, contact, statement, caseId);
                    break;
                }

                case 2:
                    witnessService.viewAllWitnesses(user);
                    break;

                case 3: {

                    System.out.print("Enter Case ID: ");
                    String caseId = sc.nextLine();

                    witnessService.viewWitnessesByCase(user, caseId);
                    break;
                }

                case 4:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= SEARCH AND FILTER =================
    public static void searchMenu(Scanner sc, User user,
                                  SearchService searchService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== SEARCH AND FILTER CASES =====");
            System.out.println("1. Search by Keyword");
            System.out.println("2. Filter by Status");
            System.out.println("3. Filter by Category");
            System.out.println("4. Filter by Priority");
            System.out.println("5. View All Sorted by Priority");
            System.out.println("6. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1:
                    System.out.print("Enter Keyword: ");
                    searchService.search(user, "KEYWORD", sc.nextLine());
                    break;

                case 2:
                    System.out.print("Enter Status (PENDING, UNDER INVESTIGATION, "
                            + "RESOLVED, CLOSED): ");
                    searchService.search(user, "STATUS", sc.nextLine());
                    break;

                case 3:
                    System.out.print("Enter Category: ");
                    searchService.search(user, "CATEGORY", sc.nextLine());
                    break;

                case 4:
                    System.out.print("Enter Priority (LOW, MEDIUM, HIGH, CRITICAL): ");
                    searchService.search(user, "PRIORITY", sc.nextLine());
                    break;

                case 5:
                    searchService.viewSortedByPriority(user);
                    break;

                case 6:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= CHAIN OF CUSTODY =================
    public static void custodyMenu(Scanner sc, User user,
                                   ChainOfCustodyService custodyService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== EVIDENCE CHAIN OF CUSTODY =====");
            System.out.println("1. Record Custody Transfer");
            System.out.println("2. View Custody Trail");
            System.out.println("3. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1: {

                    System.out.print("Enter Evidence ID: ");
                    String evidenceId = sc.nextLine();

                    System.out.print("Hand over to (username): ");
                    String receivedBy = sc.nextLine();

                    System.out.print("Enter Reason: ");
                    String reason = sc.nextLine();

                    custodyService.recordTransfer(
                            user, evidenceId, receivedBy, reason);
                    break;
                }

                case 2: {

                    System.out.print("Enter Evidence ID: ");
                    String evidenceId = sc.nextLine();

                    custodyService.viewCustodyTrail(user, evidenceId);
                    break;
                }

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
