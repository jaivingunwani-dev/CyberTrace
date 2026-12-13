package db;

import model.Case;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Reads and writes the cases table
public class CaseDAO {

    // Inserts the case, or updates it if the case ID is already in the table
    public void save(Case c) throws SQLException {

        String sql = "INSERT INTO cases (case_id, title, description, category,"
                + " status, priority, reporter_username, investigator_username)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE title = VALUES(title),"
                + " description = VALUES(description),"
                + " category = VALUES(category), status = VALUES(status),"
                + " priority = VALUES(priority),"
                + " reporter_username = VALUES(reporter_username),"
                + " investigator_username = VALUES(investigator_username)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getCaseId());
            ps.setString(2, c.getTitle());
            ps.setString(3, c.getDescription());
            ps.setString(4, c.getCategory());
            ps.setString(5, c.getStatus());
            ps.setString(6, c.getPriority());
            ps.setString(7, c.getReporterUsername());
            ps.setString(8, c.getInvestigatorUsername());

            ps.executeUpdate();
        }
    }

    // All cases, in case ID order
    public ArrayList<Case> findAll() throws SQLException {

        ArrayList<Case> list = new ArrayList<>();

        String sql = "SELECT * FROM cases"
                + " ORDER BY CAST(SUBSTRING(case_id, 2) AS UNSIGNED)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Case c = new Case(
                        rs.getString("case_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getString("reporter_username"));

                c.setStatus(rs.getString("status"));
                c.setPriority(rs.getString("priority"));
                c.setInvestigatorUsername(rs.getString("investigator_username"));

                list.add(c);
            }
        }

        return list;
    }
}
