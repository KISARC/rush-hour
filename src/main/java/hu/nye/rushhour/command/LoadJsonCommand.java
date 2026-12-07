package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.model.SavedGame;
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
        SavedGame loaded = fileService.loadFromJsonFile(path);
        if (loaded == null) {
            System.out.println("Hiba: a JSON fajl nem tolthato be (hianyzik vagy hibas): " + path
                    + ". A jelenlegi jatek valtozatlan.");
            return;
        }
        state.getBoardService().setBoard(loaded.getBoard());
        if (loaded.getPlayerName() != null) {
            state.setPlayerName(loaded.getPlayerName());
        }
        state.setPhase(GamePhase.PLAYING);
        System.out.println("Folyamatban levo jatek visszatoltve JSON-bol: " + path
                + " (jatekos: " + state.getPlayerName() + ")");
    }
}