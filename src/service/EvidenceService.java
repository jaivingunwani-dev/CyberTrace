package service;

import db.EvidenceDAO;
import model.*;
import util.IdHelper;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class EvidenceService {

    private HashMap<String, Evidence> evidenceList;
    private int evidenceCount;

    private AccessControlService accessService;
    private CaseService caseService;
    private TimelineService timelineService;
    private EvidenceDAO evidenceDao;

    // Constructor
    public EvidenceService(CaseService caseService,
                           TimelineService timelineService) {

        evidenceList = new HashMap<>();
        evidenceCount = 100;

        accessService = new AccessControlService();
        this.caseService = caseService;
        this.timelineService = timelineService;
    }

    // Connects the service to MySQL: loads the evidence saved earlier into the
    // HashMap and continues the evidence IDs after the highest saved one.
    public void useDatabase(EvidenceDAO dao) throws SQLException {

        ArrayList<Evidence> saved = dao.findAll();
        int highest = 100;

        for (Evidence e : saved) {
            evidenceList.put(e.getEvidenceId(), e);
            highest = Math.max(highest, IdHelper.numberOf(e.getEvidenceId()));
        }

        evidenceCount = highest;
        evidenceDao = dao;
    }

    // HashMap is already updated, this copies the evidence into MySQL
    private void saveToDatabase(Evidence e) {

        if (evidenceDao == null) {
            return;
        }

        try {
            evidenceDao.save(e);
        } catch (SQLException ex) {
            System.out.println("Warning: could not save evidence "
                    + e.getEvidenceId() + " to the database: " + ex.getMessage());
        }
    }

    // Add digital evidence to a case
    public void addEvidence(User user, String caseId,
                            String evidenceType, String description) {

        if (!accessService.hasPermission(user, "MANAGE_EVIDENCE")) {
            System.out.println("Access Denied!");
            return;
        }

        if (evidenceType == null || evidenceType.trim().isEmpty()
                || description == null || description.trim().isEmpty()) {
            System.out.println("Please enter valid evidence details.");
            return;
        }

        Case c = caseService.getCaseById(caseId);

        if (c == null) {
            System.out.println("Case not found!");
            return;
        }

        // An investigator can only add evidence to his own cases
        if (user.getRole().equals("INVESTIGATOR")
                && !c.getInvestigatorUsername().equals(user.getUsername())) {
            System.out.println("This case is not assigned to you!");
            return;
        }

        evidenceCount++;

        String evidenceId = "E" + evidenceCount;

        Evidence evidence = new Evidence(
                evidenceId, caseId, evidenceType,
                description, user.getUsername()
        );

        evidenceList.put(evidenceId, evidence);
        saveToDatabase(evidence);

        timelineService.addEntry(
                caseId,
                "Evidence " + evidenceId + " (" + evidenceType + ") added",
                user.getUsername()
        );

        System.out.println("Evidence added successfully!");
        System.out.println("Evidence ID: " + evidenceId);
    }

    // View all evidence
    public void viewAllEvidence(User user) {

        if (!accessService.hasPermission(user, "MANAGE_EVIDENCE")) {
            System.out.println("Access Denied!");
            return;
        }

        if (evidenceList.isEmpty()) {
            System.out.println("No evidence added yet.");
            return;
        }

        System.out.println("\n===== ALL EVIDENCE =====");

        for (Evidence evidence : evidenceList.values()) {
            evidence.displayEvidence();
        }
    }

    // View evidence of a particular case
    public void viewEvidenceByCase(User user, String caseId) {

        if (!accessService.hasPermission(user, "MANAGE_EVIDENCE")) {
            System.out.println("Access Denied!");
            return;
        }

        boolean found = false;

        System.out.println("\n===== EVIDENCE FOR CASE " + caseId + " =====");

        for (Evidence evidence : evidenceList.values()) {

            if (evidence.getCaseId().equalsIgnoreCase(caseId)) {
                evidence.displayEvidence();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No evidence found for this case.");
        }
    }

    // Used by ChainOfCustodyService
    public Evidence getEvidenceById(String evidenceId) {
        return evidenceList.get(evidenceId);
    }

    // Used by ExportService
    public ArrayList<Evidence> getAllEvidence() {
        return new ArrayList<>(evidenceList.values());
    }

    // Used by ReportService
    public int getTotalEvidence() {
        return evidenceList.size();
    }
}
