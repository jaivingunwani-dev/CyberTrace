package service;

import model.*;
import util.DateUtil;
import java.util.HashMap;

public class TaskService {

    private HashMap<String, InvestigationTask> tasks;
    private int taskCount;

    private AccessControlService accessService;
    private CaseService caseService;
    private TimelineService timelineService;
    private NotificationService notificationService;

    // Constructor
    public TaskService(CaseService caseService,
                       TimelineService timelineService,
                       NotificationService notificationService) {

        tasks = new HashMap<>();
        taskCount = 100;

        accessService = new AccessControlService();
        this.caseService = caseService;
        this.timelineService = timelineService;
        this.notificationService = notificationService;
    }

    // Admin creates a task for the investigator of a case
    public void createTask(User user, String caseId,
                           String description, String dueDate) {

        if (!accessService.hasPermission(user, "CREATE_TASK")) {
            System.out.println("Access Denied!");
            return;
        }

        Case c = caseService.getCaseById(caseId);

        if (c == null) {
            System.out.println("Case not found!");
            return;
        }

        if (c.getInvestigatorUsername().equals("NOT ASSIGNED")) {
            System.out.println("Assign an investigator to this case first!");
            return;
        }

        if (description == null || description.trim().isEmpty()) {
            System.out.println("Task description cannot be empty.");
            return;
        }

        if (!DateUtil.isValidDate(dueDate)) {
            System.out.println("Invalid date! Use dd-MM-yyyy.");
            return;
        }

        if (DateUtil.isPast(dueDate)) {
            System.out.println("Due date cannot be in the past.");
            return;
        }

        taskCount++;

        String taskId = "TK" + taskCount;

        tasks.put(taskId, new InvestigationTask(
                taskId, caseId, c.getInvestigatorUsername(),
                description, dueDate.trim()
        ));

        timelineService.addEntry(caseId,
                "Task " + taskId + " created for "
                        + c.getInvestigatorUsername(),
                user.getUsername());

        notificationService.send(c.getInvestigatorUsername(),
                "New task " + taskId + " for case " + caseId
                        + " (due " + dueDate.trim() + ")");

        System.out.println("Task created successfully!");
        System.out.println("Task ID: " + taskId);
    }

    // Admin views every task
    public void viewAllTasks(User user) {

        if (!accessService.hasPermission(user, "VIEW_ALL_TASKS")) {
            System.out.println("Access Denied!");
            return;
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks created yet.");
            return;
        }

        System.out.println("\n===== ALL TASKS =====");

        for (InvestigationTask task : tasks.values()) {
            task.displayTask();
        }
    }

    // Investigator views his own tasks
    public void viewMyTasks(User user) {

        if (!accessService.hasPermission(user, "VIEW_MY_TASKS")) {
            System.out.println("Access Denied!");
            return;
        }

        boolean found = false;

        System.out.println("\n===== MY TASKS =====");

        for (InvestigationTask task : tasks.values()) {

            if (task.getAssignedTo().equals(user.getUsername())) {
                task.displayTask();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No tasks assigned to you.");
        }
    }

    // Update the status of a task
    public void updateTaskStatus(User user, String taskId,
                                 String newStatus) {

        if (!accessService.hasPermission(user, "UPDATE_TASK")) {
            System.out.println("Access Denied!");
            return;
        }

        InvestigationTask task = tasks.get(taskId);

        if (task == null) {
            System.out.println("Task not found!");
            return;
        }

        if (!user.getRole().equals("ADMIN")
                && !task.getAssignedTo().equals(user.getUsername())) {
            System.out.println("This task is not assigned to you!");
            return;
        }

        if (!newStatus.equalsIgnoreCase("OPEN")
                && !newStatus.equalsIgnoreCase("IN PROGRESS")
                && !newStatus.equalsIgnoreCase("DONE")) {

            System.out.println("Invalid task status!");
            return;
        }

        task.setStatus(newStatus.toUpperCase());

        timelineService.addEntry(task.getCaseId(),
                "Task " + taskId + " marked " + newStatus.toUpperCase(),
                user.getUsername());

        System.out.println("Task status updated successfully!");
    }

    // Used by AnalyticsService
    public int getTotalTasks() {
        return tasks.size();
    }

    public int countByStatus(String status) {

        int count = 0;

        for (InvestigationTask task : tasks.values()) {

            if (task.getStatus().equals(status)) {
                count++;
            }
        }

        return count;
    }

    // Tasks that are not done and whose due date has passed
    public int countOverdue() {

        int count = 0;

        for (InvestigationTask task : tasks.values()) {

            if (!task.getStatus().equals("DONE")
                    && DateUtil.isPast(task.getDueDate())) {
                count++;
            }
        }

        return count;
    }
}
