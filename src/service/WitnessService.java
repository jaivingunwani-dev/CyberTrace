package service;

import model.*;
import exception.InvalidInputException;
import util.Validator;
import java.util.HashMap;

public class WitnessService {

    private HashMap<String, Witness> witnesses;
    private int witnessCount;

    private AccessControlService accessService;
    private CaseService caseService;
    private TimelineService timelineService;

    // Constructor
    public WitnessService(CaseService caseService,
                          TimelineService timelineService) {

        witnesses = new HashMap<>();
        witnessCount = 100;

        accessService = new AccessControlService();
        this.caseService = caseService;
        this.timelineService = timelineService;
    }

    // Add a witness to a case
    public void addWitness(User user, String name, String contact,
                           String statement, String caseId) {

        if (!accessService.hasPermission(user, "MANAGE_WITNESSES")) {
            System.out.println("Access Denied!");
            return;
        }

        try {
            Validator.requireNonEmpty(name, "Witness name");
            Validator.requireNonEmpty(statement, "Statement");
            Validator.requireValidContact(contact.trim());
        } catch (InvalidInputException e) {
            System.out.println(e.getMessage());
            return;
        }

        Case c = caseService.getCaseById(caseId);

        if (c == null) {
            System.out.println("Case not found!");
            return;
        }

        if (!caseService.canAccessCase(user, c)) {
            System.out.println("This case is not assigned to you!");
            return;
        }

        witnessCount++;

        String witnessId = "W" + witnessCount;

        witnesses.put(witnessId, new Witness(
                witnessId, name, contact.trim(), statement, caseId
        ));

        timelineService.addEntry(caseId,
                "Witness " + witnessId + " (" + name + ") added",
                user.getUsername());

        System.out.println("Witness added successfully!");
        System.out.println("Witness ID: " + witnessId);
    }

    // View all witnesses
    public void viewAllWitnesses(User user) {

        if (!accessService.hasPermission(user, "MANAGE_WITNESSES")) {
            System.out.println("Access Denied!");
            return;
        }

        if (witnesses.isEmpty()) {
            System.out.println("No witnesses registered yet.");
            return;
        }

        System.out.println("\n===== ALL WITNESSES =====");

        for (Witness w : witnesses.values()) {
            w.displayWitness();
        }
    }

    // View witnesses of a case
    public void viewWitnessesByCase(User user, String caseId) {

        if (!accessService.hasPermission(user, "MANAGE_WITNESSES")) {
            System.out.println("Access Denied!");
            return;
        }

        boolean found = false;

        System.out.println("\n===== WITNESSES FOR CASE " + caseId + " =====");

        for (Witness w : witnesses.values()) {

            if (w.getCaseId().equalsIgnoreCase(caseId)) {
                w.displayWitness();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No witnesses found for this case.");
        }
    }
}
