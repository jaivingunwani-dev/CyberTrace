package model;

import util.DateUtil;

public class CustodyRecord {

    private String recordId;
    private String evidenceId;
    private String handedBy;
    private String receivedBy;
    private String reason;
    private String timestamp;

    public CustodyRecord(String recordId, String evidenceId, String handedBy,
                         String receivedBy, String reason) {

        this.recordId = recordId;
        this.evidenceId = evidenceId;
        this.handedBy = handedBy;
        this.receivedBy = receivedBy;
        this.reason = reason;
        this.timestamp = DateUtil.now();
    }

    public String getRecordId() {
        return recordId;
    }

    public String getEvidenceId() {
        return evidenceId;
    }

    public void displayRecord() {

        System.out.println("[" + timestamp + "] " + handedBy
                + " -> " + receivedBy + " | Reason: " + reason);
    }
}
