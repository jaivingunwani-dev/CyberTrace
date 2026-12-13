package service;

import model.*;
import java.util.HashMap;

public class FeedbackService {

    // Case ID is the key, so only one feedback per case is possible
    private HashMap<String, Feedback> feedbackList;
    private int feedbackCount;

    private AccessControlService accessService;
    private CaseService caseService;

    // Constructor
    public FeedbackService(CaseService caseService) {

        feedbackList = new HashMap<>();
        feedbackCount = 100;

        accessService = new AccessControlService();
        this.caseService = caseService;
    }

    // Reporter gives feedback after the case is resolved or closed
    public void giveFeedback(User user, String caseId,
                             int rating, String comment) {

        if (!accessService.hasPermission(user, "GIVE_FEEDBACK")) {
            System.out.println("Access Denied!");
            return;
        }

        Case c = caseService.getCaseById(caseId);

        if (c == null
                || !c.getReporterUsername().equals(user.getUsername())) {
            System.out.println("No complaint found with this Case ID.");
            return;
        }

        if (!c.getStatus().equals("RESOLVED")
                && !c.getStatus().equals("CLOSED")) {
            System.out.println("Feedback can be given only after the case "
                    + "is resolved or closed.");
            return;
        }

        if (feedbackList.containsKey(caseId)) {
            System.out.println("You have already given feedback for this case.");
            return;
        }

        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return;
        }

        if (comment == null || comment.trim().isEmpty()) {
            comment = "No comment";
        }

        feedbackCount++;

        String feedbackId = "F" + feedbackCount;

        feedbackList.put(caseId, new Feedback(
                feedbackId, caseId, user.getUsername(), rating, comment
        ));

        System.out.println("Thank you for your feedback!");
    }

    // Admin views all feedback
    public void viewAllFeedback(User user) {

        if (!accessService.hasPermission(user, "VIEW_FEEDBACK")) {
            System.out.println("Access Denied!");
            return;
        }

        if (feedbackList.isEmpty()) {
            System.out.println("No feedback received yet.");
            return;
        }

        System.out.println("\n===== REPORTER FEEDBACK =====");

        for (Feedback feedback : feedbackList.values()) {
            feedback.displayFeedback();
        }

        System.out.println("----------------------------");
        System.out.println("Average Rating: "
                + String.format("%.1f", getAverageRating()) + "/5");
    }

    // Used by AnalyticsService
    public int getTotalFeedback() {
        return feedbackList.size();
    }

    public double getAverageRating() {

        if (feedbackList.isEmpty()) {
            return 0;
        }

        int total = 0;

        for (Feedback feedback : feedbackList.values()) {
            total = total + feedback.getRating();
        }

        return (double) total / feedbackList.size();
    }
}
