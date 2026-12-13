package model;

public class Witness {

    private String witnessId;
    private String name;
    private String contact;
    private String statement;
    private String caseId;

    public Witness(String witnessId, String name, String contact,
                   String statement, String caseId) {

        this.witnessId = witnessId;
        this.name = name;
        this.contact = contact;
        this.statement = statement;
        this.caseId = caseId;
    }

    public String getWitnessId() {
        return witnessId;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public String getStatement() {
        return statement;
    }

    public String getCaseId() {
        return caseId;
    }

    public void displayWitness() {

        System.out.println("----------------------------");
        System.out.println("Witness ID: " + witnessId);
        System.out.println("Name: " + name);
        System.out.println("Contact: " + contact);
        System.out.println("Statement: " + statement);
        System.out.println("Related Case ID: " + caseId);
    }
}
