package hu.nye.rushhour.command;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.FileService;
import hu.nye.rushhour.persistence.HighScoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.regex.Matcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommandTest {

    @Mock
    private FileService fileService;

    @Mock
    private HighScoreRepository highScoreRepository;

    private GameState state;
    private CommandRegistry registry;

    @BeforeEach
    void setUp() {
        state = new GameState(new BoardService(BoardService.getStarterBoard()));
        registry = new CommandRegistry(fileService, highScoreRepository);
    }

    @Test
    void testLifecycleCommandsAndExecution() {
        assertEquals(9, registry.getCommands().size());

        SetPlayerNameCommand nameCmd = new SetPlayerNameCommand();
        Matcher m1 = nameCmd.match("name TesztElek");
        assertTrue(m1.matches());
        nameCmd.apply(state, m1);
        assertEquals("TesztElek", state.getPlayerName());

        StartGameCommand startCmd = new StartGameCommand();
        Matcher m2 = startCmd.match("start");
        assertTrue(m2.matches());
        startCmd.apply(state, m2);
        assertEquals(GamePhase.PLAYING, state.getPhase());

        MoveCommand moveCmd = new MoveCommand();
        Matcher m3 = moveCmd.match("move A RIGHT 1");
        assertTrue(m3.matches());
        moveCmd.apply(state, m3);

        when(fileService.saveToTextFile(any(), eq("out.txt"))).thenReturn(true);
        SaveTextCommand saveTxt = new SaveTextCommand(fileService);
        Matcher m4 = saveTxt.match("savetxt out.txt");
        assertTrue(m4.matches());
        saveTxt.apply(state, m4);
        verify(fileService).saveToTextFile(any(), eq("out.txt"));

        when(fileService.saveToJsonFile(any(), eq("out.json"))).thenReturn(true);
        SaveJsonCommand saveJson = new SaveJsonCommand(fileService);
        Matcher m5 = saveJson.match("savejson out.json");
        assertTrue(m5.matches());
        saveJson.apply(state, m5);

        when(fileService.loadFromJsonFile("out.json")).thenReturn(BoardService.getStarterBoard());
        LoadJsonCommand loadJson = new LoadJsonCommand(fileService);
        Matcher m6 = loadJson.match("loadjson out.json");
        assertTrue(m6.matches());
        loadJson.apply(state, m6);

        when(fileService.loadFromTextFile("out.txt")).thenReturn(BoardService.getStarterBoard());
        LoadTextCommand loadTxt = new LoadTextCommand(fileService);
        Matcher m7 = loadTxt.match("loadtxt out.txt");
        assertTrue(m7.matches());
        loadTxt.apply(state, m7);

        when(highScoreRepository.getHighScores()).thenReturn(Map.of("TesztElek", 3));
        HighScoreCommand hsCmd = new HighScoreCommand(highScoreRepository);
        Matcher m8 = hsCmd.match("highscore");
        assertTrue(m8.matches());
        hsCmd.apply(state, m8);

        ExitCommand exitCmd = new ExitCommand();
        Matcher m9 = exitCmd.match("exit");
        assertTrue(m9.matches());
        exitCmd.apply(state, m9);
        assertTrue(state.isExitRequested());
    }
}