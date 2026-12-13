package db;

import model.Evidence;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Reads and writes the evidence table
public class EvidenceDAO {

    // Inserts the evidence, or updates it if the evidence ID is already there
    public void save(Evidence e) throws SQLException {

        String sql = "INSERT INTO evidence (evidence_id, case_id, evidence_type,"
                + " description, added_by) VALUES (?, ?, ?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE case_id = VALUES(case_id),"
                + " evidence_type = VALUES(evidence_type),"
                + " description = VALUES(description),"
                + " added_by = VALUES(added_by)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getEvidenceId());
            ps.setString(2, e.getCaseId());
            ps.setString(3, e.getEvidenceType());
            ps.setString(4, e.getDescription());
            ps.setString(5, e.getAddedBy());

            ps.executeUpdate();
        }
    }

    // All evidence, in evidence ID order
    public ArrayList<Evidence> findAll() throws SQLException {

        ArrayList<Evidence> list = new ArrayList<>();

        String sql = "SELECT * FROM evidence"
                + " ORDER BY CAST(SUBSTRING(evidence_id, 2) AS UNSIGNED)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new Evidence(
                        rs.getString("evidence_id"),
                        rs.getString("case_id"),
                        rs.getString("evidence_type"),
                        rs.getString("description"),
                        rs.getString("added_by")));
            }
        }

        return list;
    }
}
