package model;

import util.DateUtil;

public class AuditRecord {

    private String recordId;
    private String username;
    private String action;
    private String timestamp;

    public AuditRecord(String recordId, String username, String action) {

        this.recordId = recordId;
        this.username = username;
        this.action = action;
        this.timestamp = DateUtil.now();
    }

    public String getRecordId() {
        return recordId;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public void displayRecord() {

        System.out.println(recordId + " | " + timestamp + " | "
                + username + " | " + action);
    }
}
