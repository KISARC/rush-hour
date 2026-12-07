package hu.nye.rushhour.command;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.model.HeroCar;
import hu.nye.rushhour.model.ObstacleVehicle;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.SavedGame;
import hu.nye.rushhour.persistence.FileService;
import hu.nye.rushhour.persistence.HighScoreRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommandTest {

    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream captured = new ByteArrayOutputStream();

    @Mock
    private FileService fileService;

    @Mock
    private HighScoreRepository highScoreRepository;

    private Board board;
    private GameState state;
    private CommandRegistry registry;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                        new ObstacleVehicle('C', new Position(0, 5), 2, Orientation.VERTICAL)),
                true);
        state = new GameState(new BoardService(board));
        registry = new CommandRegistry(fileService, highScoreRepository);
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    private static void run(Command command, GameState state, String input) {
        Matcher matcher = command.match(input);
        assertTrue(matcher.matches(), "a parancsnak illeszkednie kell: " + input);
        command.apply(state, matcher);
    }

    @Test
    void givenRegistry_whenListingCommands_thenAllNineCommandsAreRegistered() {
        assertEquals(9, registry.getCommands().size());
    }

    @Test
    void givenCommands_whenMatchingInput_thenMatchingIsCaseInsensitiveAndTrimmed() {
        assertTrue(new ExitCommand().match("  EXIT ").matches());
        assertTrue(new MoveCommand().match("MOVE a right 2").matches());
        assertFalse(new MoveCommand().match("move a diagonal 2").matches());
    }

    @Test
    void givenCommands_whenAskingForPhases_thenMoveIsOnlyAvailableWhilePlaying() {
        assertFalse(new MoveCommand().isApplicableInPhase(GamePhase.SETUP));
        assertTrue(new MoveCommand().isApplicableInPhase(GamePhase.PLAYING));
        assertFalse(new MoveCommand().isApplicableInPhase(GamePhase.GAME_ENDED));
        assertTrue(new SetPlayerNameCommand().isApplicableInPhase(GamePhase.SETUP));
        assertFalse(new SetPlayerNameCommand().isApplicableInPhase(GamePhase.PLAYING));
        assertEquals("Move", new MoveCommand().getName());
        assertTrue(new MoveCommand().getSyntax().startsWith("move"));
    }

    @Test
    void givenSetupPhase_whenSettingName_thenPlayerNameIsStored() {
        run(new SetPlayerNameCommand(), state, "name TesztElek");

        assertEquals("TesztElek", state.getPlayerName());
    }

    @Test
    void givenSetupPhase_whenStarting_thenGameStartsOnTheSameBoard() {
        run(new StartGameCommand(fileService), state, "start");

        assertEquals(GamePhase.PLAYING, state.getPhase());
        assertEquals(board, state.getBoardService().getBoard());
        verifyNoInteractions(fileService);
    }

    @Test
    void givenFinishedGame_whenStartingAgain_thenAFreshBoardIsLoaded() {
        Board fresh = BoardService.getEmptyBoard(6, 12);
        when(fileService.loadRandomBoard()).thenReturn(fresh);
        state.setPhase(GamePhase.GAME_ENDED);

        run(new StartGameCommand(fileService), state, "start");

        assertEquals(GamePhase.PLAYING, state.getPhase());
        assertSame(fresh, state.getBoardService().getBoard());
    }

    @Test
    void givenPlayingPhase_whenMakingValidMove_thenAiAnswersImmediately() {
        state.setPhase(GamePhase.PLAYING);

        run(new MoveCommand(), state, "move A RIGHT 1");

        assertTrue(output().contains("Sikeres lepes"));
        assertTrue(output().contains("Gepi jatekos (AI) lepese"));
        assertTrue(state.getBoardService().getBoard().isHumanOnMove());
    }

    @Test
    void givenPlayingPhase_whenMakingInvalidMove_thenErrorAndBoardUnchanged() {
        state.setPhase(GamePhase.PLAYING);

        run(new MoveCommand(), state, "move A UP 1");

        assertTrue(output().contains("Hiba"));
        assertEquals(board, state.getBoardService().getBoard());
    }

    @Test
    void givenWinningMove_whenMoving_thenAiDoesNotMoveAfterwards() {
        Board nearWin = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 10), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(4, 5), 2, Orientation.HORIZONTAL)),
                true);
        state.getBoardService().setBoard(nearWin);
        state.setPhase(GamePhase.PLAYING);

        run(new MoveCommand(), state, "move A RIGHT 2");

        assertTrue(state.getBoardService().winHuman());
        assertFalse(output().contains("Gepi jatekos (AI) lepese"));
    }

    @Test
    void givenBoard_whenSavingText_thenSuccessAndFailureAreReported() {
        when(fileService.saveToTextFile(any(), eq("ok.txt"))).thenReturn(true);
        when(fileService.saveToTextFile(any(), eq("bad.txt"))).thenReturn(false);
        SaveTextCommand save = new SaveTextCommand(fileService);

        run(save, state, "savetxt ok.txt");
        assertTrue(output().contains("sikeresen"));
        run(save, state, "savetxt bad.txt");
        assertTrue(output().contains("Hiba"));
    }

    @Test
    void givenPlayerName_whenSavingJson_thenNameIsPassedToThePersistenceLayer() {
        state.setPlayerName("Elek");
        when(fileService.saveToJsonFile(any(), eq("Elek"), eq("ok.json"))).thenReturn(true);
        when(fileService.saveToJsonFile(any(), eq("Elek"), eq("bad.json"))).thenReturn(false);
        SaveJsonCommand save = new SaveJsonCommand(fileService);

        run(save, state, "savejson ok.json");
        assertTrue(output().contains("sikeresen"));
        run(save, state, "savejson bad.json");
        assertTrue(output().contains("Hiba"));
        verify(fileService).saveToJsonFile(any(), eq("Elek"), eq("ok.json"));
    }

    @Test
    void givenSavedGame_whenLoadingJson_thenBoardPhaseAndPlayerNameAreRestored() {
        Board loadedBoard = BoardService.getEmptyBoard(6, 12);
        when(fileService.loadFromJsonFile("save.json")).thenReturn(new SavedGame(loadedBoard, "Mentett"));

        run(new LoadJsonCommand(fileService), state, "loadjson save.json");

        assertSame(loadedBoard, state.getBoardService().getBoard());
        assertEquals("Mentett", state.getPlayerName());
        assertEquals(GamePhase.PLAYING, state.getPhase());
    }

    @Test
    void givenSavedGameWithoutName_whenLoadingJson_thenCurrentNameIsKept() {
        state.setPlayerName("Maradok");
        when(fileService.loadFromJsonFile("old.json"))
                .thenReturn(new SavedGame(BoardService.getEmptyBoard(6, 12), null));

        run(new LoadJsonCommand(fileService), state, "loadjson old.json");

        assertEquals("Maradok", state.getPlayerName());
    }

    @Test
    void givenMissingJson_whenLoading_thenClearErrorAndCurrentGameIsKept() {
        when(fileService.loadFromJsonFile("missing.json")).thenReturn(null);

        run(new LoadJsonCommand(fileService), state, "loadjson missing.json");

        assertTrue(output().contains("Hiba"));
        assertEquals(board, state.getBoardService().getBoard());
        assertEquals(GamePhase.SETUP, state.getPhase());
    }

    @Test
    void givenExistingTextFile_whenLoading_thenBoardIsReplaced() {
        Board loadedBoard = BoardService.getEmptyBoard(6, 12);
        when(fileService.loadFromTextFile("ok.txt")).thenReturn(loadedBoard);

        run(new LoadTextCommand(fileService), state, "loadtxt ok.txt");

        assertSame(loadedBoard, state.getBoardService().getBoard());
        assertTrue(output().contains("Palya betoltve"));
    }

    @Test
    void givenMissingTextFile_whenLoading_thenNoSuccessMessageAndCurrentGameIsKept() {
        when(fileService.loadFromTextFile("missing.txt")).thenReturn(null);

        run(new LoadTextCommand(fileService), state, "loadtxt missing.txt");

        assertTrue(output().contains("Hiba"));
        assertFalse(output().contains("Palya betoltve"));
        assertEquals(board, state.getBoardService().getBoard());
    }

    @Test
    void givenRecordedWins_whenShowingHighScores_thenTableIsPrinted() {
        when(highScoreRepository.getHighScores()).thenReturn(Map.of("TesztElek", 3));

        run(new HighScoreCommand(highScoreRepository), state, "highscore");

        assertTrue(output().contains("TesztElek"));
    }

    @Test
    void givenNoWins_whenShowingHighScores_thenEmptyMessageIsPrinted() {
        when(highScoreRepository.getHighScores()).thenReturn(Map.of());

        run(new HighScoreCommand(highScoreRepository), state, "highscore");

        assertTrue(output().contains("Meg nincs"));
    }

    @Test
    void givenRunningGame_whenExiting_thenExitIsRequested() {
        run(new ExitCommand(), state, "exit");

        assertTrue(state.isExitRequested());
    }
}
