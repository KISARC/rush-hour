package hu.nye.rushhour.command;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.FileService;

import java.util.Set;
import java.util.regex.Matcher;

public class LoadJsonCommand extends Command {
    private final FileService fileService;

    public LoadJsonCommand(FileService fileService) {
        super("LoadJSON", "loadjson <fajlnev.json>", "^loadjson\\s+(.+)$",
                Set.of(GamePhase.SETUP, GamePhase.PLAYING, GamePhase.GAME_ENDED));
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        String path = matcher.group(1).trim();
        Board loaded = fileService.loadFromJsonFile(path);
        if (loaded != null) {
            state.getBoardService().setBoard(loaded);
            state.setPhase(GamePhase.PLAYING);
            System.out.println("Folyamatban levo jatek visszatoltve JSON-bol: " + path);
        } else {
            System.out.println("Hiba: Nem sikerult betolteni a JSON fajlt!");
        }
    }
}