package hu.nye.rushhour.persistence;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.model.Board;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileServiceTest {

    @TempDir
    Path tempDir;

    private final FileService fileService = new FileService();

    @Test
    void testSaveAndLoadTextFile() {
        Board original = BoardService.getStarterBoard();
        File txtFile = tempDir.resolve("test_board.txt").toFile();

        assertTrue(fileService.saveToTextFile(original, txtFile.getAbsolutePath()));
        Board loaded = fileService.loadFromTextFile(txtFile.getAbsolutePath());
        assertEquals(original, loaded);
    }

    @Test
    void testSaveAndLoadJsonFile() {
        Board original = BoardService.getStarterBoard();
        File jsonFile = tempDir.resolve("test_board.json").toFile();

        assertTrue(fileService.saveToJsonFile(original, jsonFile.getAbsolutePath()));
        Board loaded = fileService.loadFromJsonFile(jsonFile.getAbsolutePath());
        assertEquals(original, loaded);
    }

    @Test
    void testLoadRandomBoard() {
        assertNotNull(fileService.loadRandomBoard());
    }

    @Test
    void testLoadNonExistentFiles() {
        Board fallback = fileService.loadFromTextFile("non_existent_12345.txt");
        assertNotNull(fallback);
        assertNull(fileService.loadFromJsonFile("non_existent_12345.json"));
        assertNotNull(fileService.loadInitialBoard("default_board.txt"));
        assertNotNull(fileService.loadInitialBoard("missing_resource.txt"));
    }
}