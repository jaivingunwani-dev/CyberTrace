package model;

public class InvestigationTask {

    private String taskId;
    private String caseId;
    private String assignedTo;
    private String description;
    private String dueDate;
    private String status;

    public InvestigationTask(String taskId, String caseId, String assignedTo,
                             String description, String dueDate) {

        this.taskId = taskId;
        this.caseId = caseId;
        this.assignedTo = assignedTo;
        this.description = description;
        this.dueDate = dueDate;
        this.status = "OPEN";
    }

    public String getTaskId() {
        return taskId;
    }

    public String getCaseId() {
        return caseId;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public String getDescription() {
        return description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayTask() {

        System.out.println("----------------------------");
        System.out.println("Task ID: " + taskId);
        System.out.println("Case ID: " + caseId);
        System.out.println("Assigned To: " + assignedTo);
        System.out.println("Description: " + description);
        System.out.println("Due Date: " + dueDate);
        System.out.println("Status: " + status);
    }
}
