package service;

import model.*;
import java.util.ArrayList;

public class ChainOfCustodyService {

    private ArrayList<CustodyRecord> records;
    private int recordCount;

    private AccessControlService accessService;
    private AuthService authService;
    private CaseService caseService;
    private EvidenceService evidenceService;
    private TimelineService timelineService;

    // Constructor
    public ChainOfCustodyService(AuthService authService,
                                 CaseService caseService,
                                 EvidenceService evidenceService,
                                 TimelineService timelineService) {

        records = new ArrayList<>();
        recordCount = 100;

        accessService = new AccessControlService();
        this.authService = authService;
        this.caseService = caseService;
        this.evidenceService = evidenceService;
        this.timelineService = timelineService;
    }

    // Record that evidence was handed over to another person
    public void recordTransfer(User user, String evidenceId,
                               String receivedBy, String reason) {

        if (!accessService.hasPermission(user, "MANAGE_CUSTODY")) {
            System.out.println("Access Denied!");
            return;
        }

        Evidence evidence = evidenceService.getEvidenceById(evidenceId);

        if (evidence == null) {
            System.out.println("Evidence not found!");
            return;
        }

        Case c = caseService.getCaseById(evidence.getCaseId());

        if (!caseService.canAccessCase(user, c)) {
            System.out.println("This evidence belongs to a case "
                    + "not assigned to you!");
            return;
        }

        if (reason == null || reason.trim().isEmpty()) {
            System.out.println("Please enter a reason for the transfer.");
            return;
        }

        User receiver = authService.getUserByUsername(receivedBy);

        if (receiver == null || receiver.getRole().equals("REPORTER")) {
            System.out.println("Receiver must be a registered "
                    + "investigator or admin.");
            return;
        }

        if (receivedBy.equals(user.getUsername())) {
            System.out.println("You cannot transfer evidence to yourself.");
            return;
        }

        recordCount++;

        String recordId = "CR" + recordCount;

        records.add(new CustodyRecord(
                recordId, evidenceId, user.getUsername(),
                receivedBy, reason
        ));

        timelineService.addEntry(evidence.getCaseId(),
                "Evidence " + evidenceId + " handed over to " + receivedBy,
                user.getUsername());

        System.out.println("Custody transfer recorded successfully!");
        System.out.println("Record ID: " + recordId);
    }

    // View who handled a piece of evidence
    public void viewCustodyTrail(User user, String evidenceId) {

        if (!accessService.hasPermission(user, "MANAGE_CUSTODY")) {
            System.out.println("Access Denied!");
            return;
        }

        Evidence evidence = evidenceService.getEvidenceById(evidenceId);

        if (evidence == null) {
            System.out.println("Evidence not found!");
            return;
        }

        Case c = caseService.getCaseById(evidence.getCaseId());

        if (!caseService.canAccessCase(user, c)) {
            System.out.println("This evidence belongs to a case "
                    + "not assigned to you!");
            return;
        }

        System.out.println("\n===== CUSTODY TRAIL FOR " + evidenceId + " =====");
        System.out.println("Collected by: " + evidence.getAddedBy());

        boolean found = false;

        for (CustodyRecord record : records) {

            if (record.getEvidenceId().equals(evidenceId)) {
                record.displayRecord();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No transfers recorded.");
        }
    }
}
