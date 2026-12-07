package hu.nye.rushhour.persistence;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.SavedGame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileServiceTest {

    @TempDir
    Path tempDir;

    private final FileService fileService = new FileService();

    @Test
    void givenBoard_whenSavedAndLoadedAsText_thenBoardsAreEqual() {
        Board original = BoardService.getStarterBoard();
        File txtFile = tempDir.resolve("test_board.txt").toFile();

        assertTrue(fileService.saveToTextFile(original, txtFile.getAbsolutePath()));

        assertEquals(original, fileService.loadFromTextFile(txtFile.getAbsolutePath()));
    }

    @Test
    void givenBoardAndPlayer_whenSavedAndLoadedAsJson_thenBoardTurnAndNameAreRestored() {
        Board starter = BoardService.getStarterBoard();
        BoardService service = new BoardService(starter);
        service.doMove(service.determineAllPossibleMoves().get(0));
        Board original = service.getBoard();
        assertFalse(original.isHumanOnMove());
        File jsonFile = tempDir.resolve("test_board.json").toFile();

        assertTrue(fileService.saveToJsonFile(original, "Elek", jsonFile.getAbsolutePath()));
        SavedGame loaded = fileService.loadFromJsonFile(jsonFile.getAbsolutePath());

        assertNotNull(loaded);
        assertEquals(original, loaded.getBoard());
        assertFalse(loaded.getBoard().isHumanOnMove());
        assertEquals("Elek", loaded.getPlayerName());
    }

    @Test
    void givenOldJsonWithoutPlayerName_whenLoading_thenNameIsNull() throws IOException {
        File jsonFile = tempDir.resolve("old.json").toFile();
        assertTrue(fileService.saveToJsonFile(BoardService.getStarterBoard(), "X", jsonFile.getAbsolutePath()));
        String withoutName = Files.readString(jsonFile.toPath(), StandardCharsets.UTF_8)
                .replaceAll("\\s*\"playerName\"\\s*:\\s*\"X\",", "");
        Files.writeString(jsonFile.toPath(), withoutName, StandardCharsets.UTF_8);

        SavedGame loaded = fileService.loadFromJsonFile(jsonFile.getAbsolutePath());

        assertNotNull(loaded);
        assertNull(loaded.getPlayerName());
    }

    @Test
    void givenMissingFiles_whenLoading_thenNullIsReturned() {
        assertNull(fileService.loadFromTextFile("non_existent_12345.txt"));
        assertNull(fileService.loadFromJsonFile("non_existent_12345.json"));
    }

    @Test
    void givenCorruptFiles_whenLoading_thenNullIsReturned() throws IOException {
        Path badText = tempDir.resolve("bad.txt");
        Path badJson = tempDir.resolve("bad.json");
        Files.writeString(badText, "ez nem palya\n", StandardCharsets.UTF_8);
        Files.writeString(badJson, "{ nem json", StandardCharsets.UTF_8);

        assertNull(fileService.loadFromTextFile(badText.toString()));
        assertNull(fileService.loadFromJsonFile(badJson.toString()));
    }

    @Test
    void givenUnwritablePath_whenSaving_thenFalseIsReturned() {
        String badPath = tempDir.resolve("nincs_ilyen_mappa").resolve("x.txt").toString();
        Board board = BoardService.getStarterBoard();

        assertFalse(fileService.saveToTextFile(board, badPath));
        assertFalse(fileService.saveToJsonFile(board, "Elek", badPath));
    }

    @Test
    void givenBundledResource_whenLoadingInitialBoard_thenItComesFromTheClasspathNotThePreset() {
        // a board1.txt-ben van egy 'F' jarmu, az beepitett presetben nincs
        Board board = fileService.loadInitialBoard("board1.txt");

        assertTrue(board.getVehicleById('F').isPresent());
    }

    @Test
    void givenRandomBoard_whenLoading_thenOneOfTheBundledFilesIsUsed() {
        for (int i = 0; i < 20; i++) {
            Board board = fileService.loadRandomBoard();
            assertNotNull(board);
            assertTrue(board.getVehicles().size() >= 5, "a csomagolt fajlok legalabb 5 jarmuvesek");
        }
    }

    @Test
    void givenExternalFile_whenLoadingInitialBoard_thenFileIsUsed() {
        Board original = BoardService.getEmptyBoard(5, 7);
        File txtFile = tempDir.resolve("own.txt").toFile();
        fileService.saveToTextFile(original, txtFile.getAbsolutePath());

        assertEquals(original, fileService.loadInitialBoard(txtFile.getAbsolutePath()));
    }

    @Test
    void givenCorruptExternalFile_whenLoadingInitialBoard_thenFallsBackToPreset() throws IOException {
        Path bad = tempDir.resolve("bad_start.txt");
        Files.writeString(bad, "hibas\n", StandardCharsets.UTF_8);

        assertNotNull(fileService.loadInitialBoard(bad.toString()));
    }

    @Test
    void givenUnknownResource_whenLoadingInitialBoard_thenFallsBackToPreset() {
        assertNotNull(fileService.loadInitialBoard("missing_resource.txt"));
        assertNotNull(fileService.loadInitialBoard("default_board.txt"));
    }
}
