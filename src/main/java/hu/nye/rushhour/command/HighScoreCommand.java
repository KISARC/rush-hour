package hu.nye.rushhour.command;

import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.HighScoreRepository;

import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;

public class HighScoreCommand extends Command {
    private final HighScoreRepository repository;

    public HighScoreCommand(HighScoreRepository repository) {
        super("HighScore", "highscore", "^highscore$",
                Set.of(GamePhase.SETUP, GamePhase.PLAYING, GamePhase.GAME_ENDED));
        this.repository = repository;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        Map<String, Integer> scores = repository.getHighScores();
        System.out.println("=== HIGH SCORE TABLAZAT ===");
        if (scores.isEmpty()) {
            System.out.println("Meg nincs rogzitett gyozelem.");
        } else {
            scores.forEach((player, wins) ->
                    System.out.printf(" - %-15s : %d gyozelem%n", player, wins));
        }
        System.out.println("===========================");
    }
}