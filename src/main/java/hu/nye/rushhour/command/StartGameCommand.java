package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.FileService;

import java.util.Set;
import java.util.regex.Matcher;

public class StartGameCommand extends Command {
    private final FileService fileService;

    public StartGameCommand(FileService fileService) {
        super("Start", "start", "^start$", Set.of(GamePhase.SETUP, GamePhase.GAME_ENDED));
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        if (state.getPhase() == GamePhase.GAME_ENDED) {
            state.getBoardService().setBoard(fileService.loadRandomBoard());
        }
        state.setPhase(GamePhase.PLAYING);
        System.out.println("A jatek elindult! Te vagy az 'A' celjarmuvel (kijarat: '>').");
    }
}