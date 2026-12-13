package menu;

import model.User;
import service.*;
import util.InputHelper;
import java.util.Scanner;

// Menus that only the Admin uses
public class AdminMenu {

    // ================= SET CASE PRIORITY =================
    public static void setPriority(Scanner sc, User user,
                                   CaseService caseService) {

        System.out.print("Enter Case ID: ");
        String caseId = sc.nextLine();

        System.out.println("Available Priorities: LOW, MEDIUM, HIGH, CRITICAL");
        System.out.print("Enter Priority: ");
        String priority = sc.nextLine();

        caseService.setPriority(user, caseId, priority);
    }

    // ================= TASK MANAGEMENT =================
    public static void taskMenu(Scanner sc, User user,
                                TaskService taskService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== TASK MANAGEMENT =====");
            System.out.println("1. Create Task");
            System.out.println("2. View All Tasks");
            System.out.println("3. Update Task Status");
            System.out.println("4. Back to Admin Dashboard");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1: {

                    System.out.print("Enter Case ID: ");
                    String caseId = sc.nextLine();

                    System.out.print("Enter Task Description: ");
                    String description = sc.nextLine();

                    System.out.print("Enter Due Date (dd-MM-yyyy): ");
                    String dueDate = sc.nextLine();

                    taskService.createTask(user, caseId, description, dueDate);
                    break;
                }

                case 2:
                    taskService.viewAllTasks(user);
                    break;

                case 3: {

                    System.out.print("Enter Task ID: ");
                    String taskId = sc.nextLine();

                    System.out.println("Available Statuses: OPEN, IN PROGRESS, DONE");
                    System.out.print("Enter New Status: ");
                    String status = sc.nextLine();

                    taskService.updateTaskStatus(user, taskId, status);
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

    // ================= EXPORT DATA =================
    public static void exportMenu(Scanner sc, User user,
                                  ExportService exportService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== EXPORT DATA (CSV) =====");
            System.out.println("1. Export Cases");
            System.out.println("2. Export Suspects");
            System.out.println("3. Export Evidence");
            System.out.println("4. Export Everything");
            System.out.println("5. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1:
                    exportService.exportCases(user);
                    break;

                case 2:
                    exportService.exportSuspects(user);
                    break;

                case 3:
                    exportService.exportEvidence(user);
                    break;

                case 4:
                    exportService.exportAll(user);
                    break;

                case 5:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
