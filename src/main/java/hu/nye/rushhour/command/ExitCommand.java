package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

public class ExitCommand extends Command {
    public ExitCommand() {
        super("Exit", "exit", "^exit$",
                Set.of(GamePhase.SETUP, GamePhase.PLAYING, GamePhase.GAME_ENDED));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        state.setExitRequested(true);
        System.out.println("Kilepes a jatekbol. Viszlat!");
    }
}