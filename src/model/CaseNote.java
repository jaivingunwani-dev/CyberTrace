package model;

import util.DateUtil;

public class CaseNote {

    private String noteId;
    private String caseId;
    private String author;
    private String text;
    private String timestamp;

    public CaseNote(String noteId, String caseId,
                    String author, String text) {

        this.noteId = noteId;
        this.caseId = caseId;
        this.author = author;
        this.text = text;
        this.timestamp = DateUtil.now();
    }

    public String getNoteId() {
        return noteId;
    }

    public String getCaseId() {
        return caseId;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public void displayNote() {

        System.out.println("----------------------------");
        System.out.println("Note ID: " + noteId);
        System.out.println("Written By: " + author + " on " + timestamp);
        System.out.println("Note: " + text);
    }
}
