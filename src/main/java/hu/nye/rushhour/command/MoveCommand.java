package hu.nye.rushhour.command;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.GamePhase;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.model.Move;

import java.util.Set;
import java.util.regex.Matcher;

public class MoveCommand extends Command {
    public MoveCommand() {
        super("Move", "move <jarmu_betu> <UP|DOWN|LEFT|RIGHT> <lepes_szam>",
                "^move\\s+([a-zA-Z])\\s+(up|down|left|right)\\s+(\\d+)$",
                Set.of(GamePhase.PLAYING));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        char vehicleId = Character.toUpperCase(matcher.group(1).charAt(0));
        Direction dir = Direction.valueOf(matcher.group(2).toUpperCase());
        int steps = Integer.parseInt(matcher.group(3));

        BoardService bs = state.getBoardService();
        Move move = new Move(vehicleId, dir, steps);
        if (!bs.doMove(move)) {
            System.out.println("Hiba: Ez a lepes nem hajthato vegre!");
            return;
        }
        System.out.println("Sikeres lepes: " + move);

        if (!bs.winHuman()) {
            Move aiMove = bs.doRandomMachineMove();
            if (aiMove != null) {
                System.out.println("Gepi jatekos (AI) lepese: " + aiMove);
            }
        }
    }
}