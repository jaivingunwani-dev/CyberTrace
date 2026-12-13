package menu;

import model.User;
import service.TaskService;
import util.InputHelper;
import java.util.Scanner;

// Menus that only the Investigator uses
public class InvestigatorMenu {

    // ================= MY TASKS =================
    public static void myTasksMenu(Scanner sc, User user,
                                   TaskService taskService) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== MY TASKS =====");
            System.out.println("1. View My Tasks");
            System.out.println("2. Update Task Status");
            System.out.println("3. Back");

            System.out.print("Enter your choice: ");
            int choice = InputHelper.readInt(sc);

            switch (choice) {

                case 1:
                    taskService.viewMyTasks(user);
                    break;

                case 2: {

                    System.out.print("Enter Task ID: ");
                    String taskId = sc.nextLine();

                    System.out.println("Available Statuses: OPEN, IN PROGRESS, DONE");
                    System.out.print("Enter New Status: ");
                    String status = sc.nextLine();

                    taskService.updateTaskStatus(user, taskId, status);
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
