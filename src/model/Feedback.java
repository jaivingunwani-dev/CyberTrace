package model;

public class Feedback {

    private String feedbackId;
    private String caseId;
    private String reporterUsername;
    private int rating;
    private String comment;

    public Feedback(String feedbackId, String caseId,
                    String reporterUsername, int rating, String comment) {

        this.feedbackId = feedbackId;
        this.caseId = caseId;
        this.reporterUsername = reporterUsername;
        this.rating = rating;
        this.comment = comment;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public String getCaseId() {
        return caseId;
    }

    public int getRating() {
        return rating;
    }

    public void displayFeedback() {

        System.out.println("----------------------------");
        System.out.println("Feedback ID: " + feedbackId);
        System.out.println("Case ID: " + caseId);
        System.out.println("Reporter: " + reporterUsername);
        System.out.println("Rating: " + rating + "/5");
        System.out.println("Comment: " + comment);
    }
}
