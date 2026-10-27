package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

public class SetPlayerNameCommand extends Command {
    public SetPlayerNameCommand() {
        super("Name", "name <jatekos_neve>", "^name\\s+([a-zA-Z0-9_]+)$", Set.of(GamePhase.SETUP));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        String name = matcher.group(1);
        state.setPlayerName(name);
        System.out.println("Jatekos neve beallitva: " + name);
    }
}