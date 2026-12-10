package service;

import model.*;
import java.util.ArrayList;

public class SearchService {

    private AccessControlService accessService;
    private CaseService caseService;

    // Constructor
    public SearchService(CaseService caseService) {

        accessService = new AccessControlService();
        this.caseService = caseService;
    }

    // Admin sees every case, an investigator sees only his own cases
    private ArrayList<Case> getVisibleCases(User user) {

        ArrayList<Case> visible = new ArrayList<>();

        for (Case c : caseService.getAllCases()) {

            if (caseService.canAccessCase(user, c)) {
                visible.add(c);
            }
        }

        return visible;
    }

    // field can be KEYWORD, STATUS, CATEGORY or PRIORITY
    public void search(User user, String field, String value) {

        if (!accessService.hasPermission(user, "SEARCH_CASES")) {
            System.out.println("Access Denied!");
            return;
        }

        if (value == null || value.trim().isEmpty()) {
            System.out.println("Please enter a value to search.");
            return;
        }

        String text = value.trim().toLowerCase();

        ArrayList<Case> results = new ArrayList<>();

        for (Case c : getVisibleCases(user)) {

            boolean match = false;

            if (field.equals("KEYWORD")) {
                match = c.getTitle().toLowerCase().contains(text)
                        || c.getDescription().toLowerCase().contains(text)
                        || c.getCategory().toLowerCase().contains(text);

            } else if (field.equals("STATUS")) {
                match = c.getStatus().toLowerCase().equals(text);

            } else if (field.equals("CATEGORY")) {
                match = c.getCategory().toLowerCase().contains(text);

            } else if (field.equals("PRIORITY")) {
                match = c.getPriority().toLowerCase().equals(text);
            }

            if (match) {
                results.add(c);
            }
        }

        showResults(results);
    }

    // Show cases with the most urgent first
    public void viewSortedByPriority(User user) {

        if (!accessService.hasPermission(user, "SEARCH_CASES")) {
            System.out.println("Access Denied!");
            return;
        }

        ArrayList<Case> list = getVisibleCases(user);

        // Higher ordinal means more urgent (CRITICAL is the last one)
        list.sort((a, b) -> rank(b) - rank(a));

        showResults(list);
    }

    private int rank(Case c) {

        Priority p = Priority.fromString(c.getPriority());

        if (p == null) {
            return 0;
        }

        return p.ordinal();
    }

    private void showResults(ArrayList<Case> results) {

        if (results.isEmpty()) {
            System.out.println("No cases found.");
            return;
        }

        System.out.println("\n" + results.size() + " case(s) found:");

        for (Case c : results) {
            caseService.displayCase(c);
        }
    }
}
