package service;

import model.*;
import java.util.ArrayList;
import java.util.HashMap;

public class AnalyticsService {

    private AccessControlService accessService;
    private CaseService caseService;
    private TaskService taskService;
    private FeedbackService feedbackService;
    private AuditService auditService;

    // Constructor
    public AnalyticsService(CaseService caseService,
                            TaskService taskService,
                            FeedbackService feedbackService,
                            AuditService auditService) {

        accessService = new AccessControlService();

        this.caseService = caseService;
        this.taskService = taskService;
        this.feedbackService = feedbackService;
        this.auditService = auditService;
    }

    // Deeper analysis than the system summary report (Admin)
    public void generateAnalytics(User user) {

        if (!accessService.hasPermission(user, "VIEW_REPORTS")) {
            System.out.println("Access Denied!");
            return;
        }

        ArrayList<Case> allCases = caseService.getAllCases();

        System.out.println("\n===== ANALYTICS REPORT =====");

        if (allCases.isEmpty()) {
            System.out.println("No cases registered yet.");
            return;
        }

        HashMap<String, Integer> byCategory = new HashMap<>();
        HashMap<String, Integer> byPriority = new HashMap<>();
        HashMap<String, Integer> workload = new HashMap<>();

        int finished = 0;

        for (Case c : allCases) {

            addCount(byCategory, c.getCategory().trim().toUpperCase());
            addCount(byPriority, c.getPriority());

            if (!c.getInvestigatorUsername().equals("NOT ASSIGNED")) {
                addCount(workload, c.getInvestigatorUsername());
            }

            if (c.getStatus().equals("RESOLVED")
                    || c.getStatus().equals("CLOSED")) {
                finished++;
            }
        }

        System.out.println("\n--- Cases by Crime Category ---");
        printCounts(byCategory);

        System.out.println("\n--- Cases by Priority ---");
        printCounts(byPriority);

        System.out.println("\n--- Investigator Workload ---");

        if (workload.isEmpty()) {
            System.out.println("No cases assigned yet.");
        } else {
            printCounts(workload);
        }

        double rate = finished * 100.0 / allCases.size();

        System.out.println("\n--- Performance ---");
        System.out.println("Resolution Rate: "
                + String.format("%.1f", rate) + "%");
        System.out.println("Total Tasks: " + taskService.getTotalTasks());
        System.out.println("Overdue Tasks: " + taskService.countOverdue());

        if (feedbackService.getTotalFeedback() == 0) {
            System.out.println("Average Feedback Rating: no feedback yet");
        } else {
            System.out.println("Average Feedback Rating: "
                    + String.format("%.1f", feedbackService.getAverageRating())
                    + "/5 (" + feedbackService.getTotalFeedback()
                    + " responses)");
        }

        System.out.println("\n--- Security ---");
        System.out.println("Failed Login Attempts: "
                + auditService.countByAction("LOGIN FAILED"));
    }

    private void addCount(HashMap<String, Integer> map, String key) {

        if (map.containsKey(key)) {
            map.put(key, map.get(key) + 1);
        } else {
            map.put(key, 1);
        }
    }

    private void printCounts(HashMap<String, Integer> map) {

        for (String key : map.keySet()) {
            System.out.println(key + ": " + map.get(key));
        }
    }
}
