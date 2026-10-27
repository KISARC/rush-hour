package hu.nye.rushhour.command;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.FileService;

import java.util.Set;
import java.util.regex.Matcher;

public class LoadTextCommand extends Command {
    private final FileService fileService;

    public LoadTextCommand(FileService fileService) {
        super("LoadText", "loadtxt <fajlnev.txt>", "^loadtxt\\s+(.+)$",
                Set.of(GamePhase.SETUP, GamePhase.PLAYING, GamePhase.GAME_ENDED));
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        String path = matcher.group(1).trim();
        Board loaded = fileService.loadFromTextFile(path);
        state.getBoardService().setBoard(loaded);
        System.out.println("Palya betoltve: " + path);
    }
}