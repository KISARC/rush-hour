package hu.nye.rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DbInit {
    private static final Logger LOGGER = LoggerFactory.getLogger(DbInit.class);
    private final String dbUrl;

    public DbInit(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS high_scores ("
                + "player_name VARCHAR(100) PRIMARY KEY, "
                + "wins INT NOT NULL"
                + ");";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            LOGGER.info("Adatbazis inicializalva.");
        } catch (SQLException e) {
            LOGGER.error("Adatbazis inicializacios hiba", e);
        }
    }

    public String getDbUrl() {
        return dbUrl;
    }
}