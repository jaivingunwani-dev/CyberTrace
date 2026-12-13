package service;

import model.*;
import java.util.ArrayList;

public class CaseNoteService {

    private ArrayList<CaseNote> notes;
    private int noteCount;

    private AccessControlService accessService;
    private CaseService caseService;
    private TimelineService timelineService;

    // Constructor
    public CaseNoteService(CaseService caseService,
                           TimelineService timelineService) {

        notes = new ArrayList<>();
        noteCount = 100;

        accessService = new AccessControlService();
        this.caseService = caseService;
        this.timelineService = timelineService;
    }

    // Add an investigation note to a case
    public void addNote(User user, String caseId, String text) {

        if (!accessService.hasPermission(user, "MANAGE_NOTES")) {
            System.out.println("Access Denied!");
            return;
        }

        if (text == null || text.trim().isEmpty()) {
            System.out.println("Note cannot be empty.");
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

        noteCount++;

        String noteId = "NT" + noteCount;

        notes.add(new CaseNote(noteId, caseId, user.getUsername(), text));

        timelineService.addEntry(caseId, "Note " + noteId + " added",
                user.getUsername());

        System.out.println("Note added successfully!");
        System.out.println("Note ID: " + noteId);
    }

    // View all notes of a case
    public void viewNotesByCase(User user, String caseId) {

        if (!accessService.hasPermission(user, "MANAGE_NOTES")) {
            System.out.println("Access Denied!");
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

        boolean found = false;

        System.out.println("\n===== NOTES FOR CASE " + caseId + " =====");

        for (CaseNote note : notes) {

            if (note.getCaseId().equals(caseId)) {
                note.displayNote();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No notes found for this case.");
        }
    }
}
