package hu.nye.rushhour;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.command.Command;
import hu.nye.rushhour.command.CommandRegistry;
import hu.nye.rushhour.command.MoveCommand;
import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.HighScoreRepository;

import java.io.InputStream;
import java.util.Scanner;
import java.util.regex.Matcher;

public class GameEngine implements Runnable {
    private final GameState state;
    private final CommandRegistry commandRegistry;
    private final HighScoreRepository highScoreRepository;
    private final InputStream input;

    public GameEngine(GameState state, CommandRegistry commandRegistry,
                      HighScoreRepository highScoreRepository) {
        this(state, commandRegistry, highScoreRepository, System.in);
    }

    public GameEngine(GameState state, CommandRegistry commandRegistry,
                      HighScoreRepository highScoreRepository, InputStream input) {
        this.state = state;
        this.commandRegistry = commandRegistry;
        this.highScoreRepository = highScoreRepository;
        this.input = input;
    }

    public void start() {
        run();
    }

    @Override
    public void run() {
        try (Scanner scanner = new Scanner(input)) {
            System.out.println("=== RUSH HOUR NxM PARANCSSOROS JATEK ===");
            while (!state.isExitRequested()) {
                System.out.println("\nAktualis fazis: [" + state.getPhase() + "] | Jatekos: " + state.getPlayerName());
                System.out.print(state.getBoardService().renderBoard());

                System.out.println("Elerheto parancsok:");
                for (Command cmd : commandRegistry.getCommands()) {
                    if (cmd.isApplicableInPhase(state.getPhase())) {
                        System.out.println("  - " + cmd.getSyntax());
                    }
                }

                System.out.print("\nParancs > ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }

                Command matchedCommand = null;
                Matcher matchedMatcher = null;
                for (Command cmd : commandRegistry.getCommands()) {
                    Matcher m = cmd.match(input);
                    if (m.matches() && cmd.isApplicableInPhase(state.getPhase())) {
                        matchedCommand = cmd;
                        matchedMatcher = m;
                        break;
                    }
                }

                if (matchedCommand == null) {
                    System.out.println("Hiba: Ismeretlen parancs vagy ebben a fazisban nem hasznalhato!");
                    continue;
                }

                matchedCommand.apply(state, matchedMatcher);


                if (matchedCommand instanceof MoveCommand) {
                    checkGameEnd();
                }
            }
        }
    }

    private void checkGameEnd() {
        if (state.getPhase() != GamePhase.PLAYING) {
            return;
        }
        BoardService bs = state.getBoardService();
        if (bs.winHuman()) {
            System.out.println("\n*** GRATULALOK, " + state.getPlayerName() + "! NYERTEL! ***");
            highScoreRepository.recordWin(state.getPlayerName());
            state.setPhase(GamePhase.GAME_ENDED);
        } else if (bs.winMachine()) {
            System.out.println("\n*** A GEPI JATEKOS (AI) NYERT! ***");
            highScoreRepository.recordWin("AI_Bot");
            state.setPhase(GamePhase.GAME_ENDED);
        }
    }
}