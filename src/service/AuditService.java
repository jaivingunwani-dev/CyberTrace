package service;

import model.*;
import java.util.ArrayList;

public class AuditService {

    private ArrayList<AuditRecord> records;
    private int recordCount;

    private AccessControlService accessService;

    // Constructor
    public AuditService() {

        records = new ArrayList<>();
        recordCount = 100;

        accessService = new AccessControlService();
    }

    // Record something that happened in the system
    public void log(String username, String action) {

        recordCount++;

        String recordId = "L" + recordCount;

        records.add(new AuditRecord(recordId, username, action));
    }

    // View the complete audit log (Admin only)
    public void viewAuditLog(User user) {

        if (!accessService.hasPermission(user, "VIEW_AUDIT_LOG")) {
            System.out.println("Access Denied!");
            return;
        }

        if (records.isEmpty()) {
            System.out.println("Audit log is empty.");
            return;
        }

        System.out.println("\n===== AUDIT LOG =====");

        for (AuditRecord record : records) {
            record.displayRecord();
        }
    }

    // Used by AnalyticsService
    public int countByAction(String action) {

        int count = 0;

        for (AuditRecord record : records) {

            if (record.getAction().equals(action)) {
                count++;
            }
        }

        return count;
    }
}
