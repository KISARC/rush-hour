package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

public class StartGameCommand extends Command {
    public StartGameCommand() {
        super("Start", "start", "^start$", Set.of(GamePhase.SETUP, GamePhase.GAME_ENDED));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        state.setPhase(GamePhase.PLAYING);
        System.out.println("A jatek elindult! Te vagy az 'A' celjarmuvel (kijarat: '>').");
    }
}