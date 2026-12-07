package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.FileService;

import java.util.Set;
import java.util.regex.Matcher;

public class SaveJsonCommand extends Command {
    private final FileService fileService;

    public SaveJsonCommand(FileService fileService) {
        super("SaveJSON", "savejson <fajlnev.json>", "^savejson\\s+(.+)$",
                Set.of(GamePhase.SETUP, GamePhase.PLAYING));
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        String path = matcher.group(1).trim();
        if (fileService.saveToJsonFile(state.getBoardService().getBoard(), state.getPlayerName(), path)) {
            System.out.println("Jatekallas sikeresen elmentve JSON fajlba: " + path);
        } else {
            System.out.println("Hiba a JSON mentesekor!");
        }
    }
}