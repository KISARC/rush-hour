package hu.nye.rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class HighScoreRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreRepository.class);
    private final String dbUrl;

    public HighScoreRepository(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void recordWin(String playerName) {
        String selectSql = "SELECT wins FROM high_scores WHERE player_name = ?";
        String insertSql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";
        String updateSql = "UPDATE high_scores SET wins = wins + 1 WHERE player_name = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, playerName);
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, playerName);
                        updateStmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, playerName);
                        insertStmt.executeUpdate();
                    }
                }
            }
            LOGGER.info("Gyozelem rogzitve: {}", playerName);
        } catch (SQLException e) {
            LOGGER.error("Hiba a gyozelem mentese soran", e);
        }
    }

    public Map<String, Integer> getHighScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                scores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            LOGGER.error("Hiba a high score lekerdezese soran", e);
        }
        return scores;
    }
}