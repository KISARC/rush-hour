package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.FileService;

import java.util.Set;
import java.util.regex.Matcher;

public class SaveTextCommand extends Command {
    private final FileService fileService;

    public SaveTextCommand(FileService fileService) {
        super("SaveText", "savetxt <fajlnev.txt>", "^savetxt\\s+(.+)$",
                Set.of(GamePhase.SETUP, GamePhase.PLAYING));
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        String path = matcher.group(1).trim();
        if (fileService.saveToTextFile(state.getBoardService().getBoard(), path)) {
            System.out.println("Allas sikeresen kimentve szovegfajlba: " + path);
        } else {
            System.out.println("Hiba a fajl mentese soran!");
        }
    }
}