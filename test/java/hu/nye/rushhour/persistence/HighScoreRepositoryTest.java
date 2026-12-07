package hu.nye.rushhour.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HighScoreRepositoryTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String UNREACHABLE_DB_URL = "jdbc:h2:mem:does_not_exist;IFEXISTS=TRUE";
    private HighScoreRepository repository;

    @BeforeEach
    void setUp() {
        DbInit dbInit = new DbInit(TEST_DB_URL);
        dbInit.initDatabase();
        repository = new HighScoreRepository(dbInit.getDbUrl());
    }

    @Test
    void givenRecordedWins_whenQueryingHighScores_thenCountsAreSummedPerPlayer() {
        repository.recordWin("Alice");
        repository.recordWin("Alice");
        repository.recordWin("Bob");

        Map<String, Integer> scores = repository.getHighScores();

        assertEquals(2, scores.get("Alice"));
        assertEquals(1, scores.get("Bob"));
    }

    @Test
    void givenHighScores_whenQuerying_thenSortedByWinsDescending() {
        repository.recordWin("Zed");
        repository.recordWin("Zed");
        repository.recordWin("Zed");
        repository.recordWin("Amy");

        assertEquals("Zed", repository.getHighScores().keySet().iterator().next());
    }

    @Test
    void givenUnreachableDatabase_whenUsingRepositoryAndInit_thenNoExceptionEscapes() {
        HighScoreRepository broken = new HighScoreRepository(UNREACHABLE_DB_URL);

        assertDoesNotThrow(() -> new DbInit(UNREACHABLE_DB_URL).initDatabase());
        assertDoesNotThrow(() -> broken.recordWin("Nobody"));
        assertTrue(broken.getHighScores().isEmpty());
    }
}
