package db;

import model.Suspect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Reads and writes the suspects table
public class SuspectDAO {

    // Inserts the suspect, or updates it if the suspect ID is already there
    public void save(Suspect s) throws SQLException {

        String sql = "INSERT INTO suspects (suspect_id, name, description,"
                + " case_id, status) VALUES (?, ?, ?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE name = VALUES(name),"
                + " description = VALUES(description),"
                + " case_id = VALUES(case_id), status = VALUES(status)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getSuspectId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getDescription());
            ps.setString(4, s.getCaseId());
            ps.setString(5, s.getStatus());

            ps.executeUpdate();
        }
    }

    // All suspects, in suspect ID order
    public ArrayList<Suspect> findAll() throws SQLException {

        ArrayList<Suspect> list = new ArrayList<>();

        String sql = "SELECT * FROM suspects"
                + " ORDER BY CAST(SUBSTRING(suspect_id, 2) AS UNSIGNED)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Suspect s = new Suspect(
                        rs.getString("suspect_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("case_id"));

                s.setStatus(rs.getString("status"));

                list.add(s);
            }
        }

        return list;
    }
}
