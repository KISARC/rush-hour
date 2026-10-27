package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class Command {
    private final String name;
    private final String syntax;
    private final Pattern pattern;
    protected final Set<GamePhase> allowedPhases;

    protected Command(String name, String syntax, String regex, Set<GamePhase> allowedPhases) {
        this.name = name;
        this.syntax = syntax;
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        this.allowedPhases = allowedPhases;
    }

    public Matcher match(String input) {
        return pattern.matcher(input.trim());
    }

    public boolean isApplicableInPhase(GamePhase phase) {
        return allowedPhases.contains(phase);
    }

    public abstract void apply(GameState state, Matcher matcher);

    public String getName() {
        return name;
    }

    public String getSyntax() {
        return syntax;
    }
}