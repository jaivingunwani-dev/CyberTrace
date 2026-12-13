package service;

import db.CaseDAO;
import db.EvidenceDAO;
import db.SuspectDAO;
import model.*;
import exception.ExportException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public class ExportService {

    private AccessControlService accessService;
    private CaseService caseService;
    private SuspectService suspectService;
    private EvidenceService evidenceService;

    // When these are set, the CSV files are created from the MySQL tables
    private CaseDAO caseDao;
    private SuspectDAO suspectDao;
    private EvidenceDAO evidenceDao;

    // Constructor
    public ExportService(CaseService caseService,
                         SuspectService suspectService,
                         EvidenceService evidenceService) {

        accessService = new AccessControlService();

        this.caseService = caseService;
        this.suspectService = suspectService;
        this.evidenceService = evidenceService;
    }

    // Export from MySQL instead of the in-memory HashMaps
    public void useDatabase(CaseDAO caseDao, SuspectDAO suspectDao,
                            EvidenceDAO evidenceDao) {

        this.caseDao = caseDao;
        this.suspectDao = suspectDao;
        this.evidenceDao = evidenceDao;
    }

    public void exportCases(User user) {

        if (!accessService.hasPermission(user, "EXPORT_DATA")) {
            System.out.println("Access Denied!");
            return;
        }

        try {
            String path = writeFile("cases.csv",
                    "CaseID,Title,Description,Category,Status,Priority,"
                            + "Reporter,Investigator",
                    loadCases());

            System.out.println("Cases exported to: " + path);

        } catch (ExportException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    public void exportSuspects(User user) {

        if (!accessService.hasPermission(user, "EXPORT_DATA")) {
            System.out.println("Access Denied!");
            return;
        }

        try {
            String path = writeFile("suspects.csv",
                    "SuspectID,Name,Description,CaseID,Status",
                    loadSuspects());

            System.out.println("Suspects exported to: " + path);

        } catch (ExportException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    public void exportEvidence(User user) {

        if (!accessService.hasPermission(user, "EXPORT_DATA")) {
            System.out.println("Access Denied!");
            return;
        }

        try {
            String path = writeFile("evidence.csv",
                    "EvidenceID,CaseID,Type,Description,AddedBy",
                    loadEvidence());

            System.out.println("Evidence exported to: " + path);

        } catch (ExportException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    public void exportAll(User user) {

        exportCases(user);
        exportSuspects(user);
        exportEvidence(user);
    }

    // The three methods below read the rows from MySQL. If the database is
    // not connected they fall back to the data held in memory.
    private ArrayList<Case> loadCases() throws ExportException {

        if (caseDao == null) {
            System.out.println("Database not connected - using data in memory.");
            return caseService.getAllCases();
        }

        try {
            return caseDao.findAll();
        } catch (SQLException e) {
            throw new ExportException("Could not read cases from the database", e);
        }
    }

    private ArrayList<Suspect> loadSuspects() throws ExportException {

        if (suspectDao == null) {
            System.out.println("Database not connected - using data in memory.");
            return suspectService.getAllSuspects();
        }

        try {
            return suspectDao.findAll();
        } catch (SQLException e) {
            throw new ExportException("Could not read suspects from the database", e);
        }
    }

    private ArrayList<Evidence> loadEvidence() throws ExportException {

        if (evidenceDao == null) {
            System.out.println("Database not connected - using data in memory.");
            return evidenceService.getAllEvidence();
        }

        try {
            return evidenceDao.findAll();
        } catch (SQLException e) {
            throw new ExportException("Could not read evidence from the database", e);
        }
    }

    // Writes the header and one line per item into exports/<fileName>
    private String writeFile(String fileName, String header,
                             ArrayList<? extends Exportable> items)
            throws ExportException {

        File folder = new File("exports");
        folder.mkdirs();

        File file = new File(folder, fileName);

        try (FileWriter writer = new FileWriter(file)) {

            writer.write(header + "\n");

            for (Exportable item : items) {
                writer.write(item.toCsvLine() + "\n");
            }

        } catch (IOException e) {
            throw new ExportException(
                    "Could not write " + fileName, e);
        }

        return file.getAbsolutePath();
    }
}
