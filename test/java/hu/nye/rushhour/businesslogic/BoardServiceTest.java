package hu.nye.rushhour.businesslogic;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.HeroCar;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.ObstacleVehicle;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    @Mock
    private Random mockRandom;

    private BoardService boardService;

    @BeforeEach
    void setUp() {
        Board board = new Board(
                6, 12,
                new Position(2, 11),
                new Position(3, 0),
                List.of(
                        new HeroCar('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                        new ObstacleVehicle('D', new Position(1, 6), 3, Orientation.VERTICAL)
                ),
                true
        );
        boardService = new BoardService(board, mockRandom);
    }

    private static BoardService serviceWith(Board board) {
        return new BoardService(board);
    }

    @Test
    void givenHorizontalHero_whenMovingRightTwo_thenPositionChangesAndTurnPasses() {
        Move move = new Move('A', Direction.RIGHT, 2);

        assertTrue(boardService.isValidMove(move));
        assertTrue(boardService.doMove(move));

        assertEquals(new Position(2, 3), boardService.getBoard().getVehicleById('A').get().getPosition());
        assertFalse(boardService.getBoard().isHumanOnMove());
    }

    @Test
    void givenInvalidMoves_whenDoMove_thenAllRejectedAndBoardUnchanged() {
        Board before = boardService.getBoard();

        assertFalse(boardService.doMove(new Move('A', Direction.UP, 1)));
        assertFalse(boardService.doMove(new Move('A', Direction.RIGHT, 0)));
        assertFalse(boardService.doMove(new Move('Z', Direction.RIGHT, 1)));
        assertFalse(boardService.doMove(new Move('A', Direction.LEFT, 5)));
        assertFalse(boardService.doMove(new Move('A', Direction.RIGHT, 5)));

        assertEquals(before, boardService.getBoard());
    }

    @Test
    void givenHeroAtExit_whenItIsStillPartlyOnBoard_thenNobodyWinsYet() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 8), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(3, 5), 2, Orientation.HORIZONTAL)), true);
        BoardService service = serviceWith(board);

        assertTrue(service.doMove(new Move('A', Direction.RIGHT, 2)));

        assertTrue(service.getBoard().getVehicleById('A').get().getOccupiedPositions()
                .contains(new Position(2, 11)));
        assertFalse(service.winHuman());
    }

    @Test
    void givenHeroAtExit_whenSlidingOffTheBoard_thenHumanWins() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 8), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(3, 5), 2, Orientation.HORIZONTAL)), true);
        BoardService service = serviceWith(board);

        assertTrue(service.doMove(new Move('A', Direction.RIGHT, 4)));

        assertTrue(service.winHuman());
        assertFalse(service.winMachine());
    }

    @Test
    void givenHero_whenSlidingFurtherThanFullyOffTheBoard_thenMoveRejectedAndMoveListIsFinite() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 8), 2, Orientation.HORIZONTAL)), true);
        BoardService service = serviceWith(board);

        assertTrue(service.isValidMove(new Move('A', Direction.RIGHT, 4)));
        assertFalse(service.isValidMove(new Move('A', Direction.RIGHT, 5)));
        assertTrue(service.determinePossibleMovesForVehicle('A').contains(new Move('A', Direction.RIGHT, 4)));
        assertFalse(service.determinePossibleMovesForVehicle('A').contains(new Move('A', Direction.RIGHT, 5)));
    }

    @Test
    void givenMachineHero_whenSlidingOffThroughItsExit_thenMachineWins() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 5), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(3, 1), 2, Orientation.HORIZONTAL)), true);
        BoardService service = serviceWith(board);

        assertTrue(service.doMove(new Move('B', Direction.LEFT, 1)));
        assertFalse(service.winMachine());
        assertTrue(service.doMove(new Move('B', Direction.LEFT, 2)));

        assertTrue(service.winMachine());
        assertFalse(service.winHuman());
    }

    @Test
    void givenVerticalHeroes_whenSlidingOffThroughTopAndBottomExits_thenTheyWin() {
        Board board = new Board(6, 6, new Position(0, 2), new Position(5, 3),
                List.of(new HeroCar('A', new Position(1, 2), 2, Orientation.VERTICAL),
                        new HeroCar('B', new Position(3, 3), 2, Orientation.VERTICAL)), true);
        BoardService service = serviceWith(board);

        assertTrue(service.doMove(new Move('A', Direction.UP, 3)));
        assertTrue(service.winHuman());
        assertTrue(service.doMove(new Move('B', Direction.DOWN, 3)));
        assertTrue(service.winMachine());
    }

    @Test
    void givenHero_whenLeavingTheBoardAwayFromItsOwnExit_thenMoveRejected() {
        assertFalse(boardService.isValidMove(new Move('A', Direction.LEFT, 2)));
        assertFalse(boardService.isValidMove(new Move('B', Direction.RIGHT, 3)));

        Board sideExit = new Board(6, 6, new Position(2, 5), new Position(3, 0),
                List.of(new HeroCar('A', new Position(4, 3), 2, Orientation.HORIZONTAL)), true);
        // a hos auto masik sorban nem hagyhatja el a palyat
        assertFalse(serviceWith(sideExit).isValidMove(new Move('A', Direction.RIGHT, 2)));
    }

    @Test
    void givenObstacleOrBlockedHero_whenLeavingTheBoard_thenMoveRejected() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                        new ObstacleVehicle('E', new Position(2, 9), 2, Orientation.HORIZONTAL),
                        new ObstacleVehicle('V', new Position(1, 5), 2, Orientation.VERTICAL)), true);
        BoardService service = serviceWith(board);

        assertTrue(service.isValidMove(new Move('E', Direction.RIGHT, 1)));
        assertFalse(service.isValidMove(new Move('E', Direction.RIGHT, 2)));
        assertFalse(service.isValidMove(new Move('V', Direction.UP, 2)));
        assertFalse(service.isValidMove(new Move('A', Direction.RIGHT, 8)));
    }

    @Test
    void givenHeroBlockedByVehicleInExitRow_whenSlidingOff_thenMoveRejected() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 8), 2, Orientation.HORIZONTAL),
                        new ObstacleVehicle('V', new Position(1, 11), 3, Orientation.VERTICAL)), true);

        assertFalse(serviceWith(board).isValidMove(new Move('A', Direction.RIGHT, 4)));
        assertTrue(serviceWith(board).isValidMove(new Move('A', Direction.RIGHT, 1)));
    }

    @Test
    void givenNoHeroOnBoard_whenCheckingWin_thenNobodyWins() {
        BoardService service = serviceWith(BoardService.getEmptyBoard(6, 12));

        assertFalse(service.winHuman());
        assertFalse(service.winMachine());
    }

    @Test
    void givenMockedRandom_whenMachineMoves_thenFirstPossibleMoveIsChosen() {
        when(mockRandom.nextInt(anyInt())).thenReturn(0);

        Move aiMove = boardService.doRandomMachineMove();

        assertNotNull(aiMove);
        // az elso jarmu az 'A', az elso iranya (UP/DOWN kimarad) a LEFT 1
        assertEquals(new Move('A', Direction.LEFT, 1), aiMove);
    }

    @Test
    void givenEmptyBoard_whenMachineMoves_thenNullIsReturned() {
        BoardService emptyService = serviceWith(BoardService.getEmptyBoard(6, 12));

        assertNull(emptyService.doRandomMachineMove());
    }

    @Test
    void givenBoard_whenRendering_thenVehiclesAndExitsAreShown() {
        String rendered = boardService.renderBoard();

        assertTrue(rendered.contains("A"));
        assertTrue(rendered.contains("B"));
        assertTrue(rendered.contains(">"));
        assertTrue(rendered.contains("<"));
        assertTrue(rendered.startsWith("   a b c"));
    }

    @Test
    void givenHeroPartlyOffBoard_whenRendering_thenOnlyVisiblePartIsDrawn() {
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0),
                List.of(new HeroCar('A', new Position(2, 11), 2, Orientation.HORIZONTAL)), true);

        String rendered = serviceWith(board).renderBoard();

        assertEquals(1, rendered.chars().filter(ch -> ch == 'A').count());
    }

    @Test
    void givenVerticalVehicle_whenMoving_thenOnlyVerticalMovesAreAllowed() {
        ObstacleVehicle v = new ObstacleVehicle('V', new Position(2, 2), 2, Orientation.VERTICAL);
        Board b = new Board(6, 6, new Position(0, 5), new Position(5, 0), List.of(v), true);
        BoardService bs = serviceWith(b);

        assertTrue(bs.doMove(new Move('V', Direction.UP, 1)));
        assertTrue(bs.doMove(new Move('V', Direction.DOWN, 2)));
        assertFalse(bs.doMove(new Move('V', Direction.LEFT, 1)));
    }

    @Test
    void givenVehicle_whenListingMoves_thenAllReachableStepsAreReturned() {
        List<Move> moves = boardService.determinePossibleMovesForVehicle('D');

        assertTrue(moves.contains(new Move('D', Direction.UP, 1)));
        assertTrue(moves.contains(new Move('D', Direction.DOWN, 2)));
        assertFalse(moves.contains(new Move('D', Direction.DOWN, 3)));
        assertTrue(boardService.determinePossibleMovesForVehicle('Z').isEmpty());
        assertFalse(boardService.determineAllPossibleMoves().isEmpty());
    }

    @Test
    void givenPositions_whenCheckingFits_thenBoundsAreRespected() {
        assertTrue(boardService.fits(new Position(0, 0)));
        assertTrue(boardService.fits(new Position(5, 11)));
        assertFalse(boardService.fits(new Position(-1, 0)));
        assertFalse(boardService.fits(new Position(0, 12)));
        assertFalse(boardService.fits(new Position(6, 0)));
    }

    @Test
    void givenPresetBoards_whenRequested_thenThreeValidBoardsExist() {
        assertEquals(3, BoardService.getPresetBoards().size());
        assertTrue(BoardService.getPresetBoards().contains(BoardService.getStarterBoard()));
    }

    @Test
    void givenNewBoard_whenSettingIt_thenServiceUsesIt() {
        Board empty = BoardService.getEmptyBoard(4, 4);

        boardService.setBoard(empty);

        assertEquals(empty, boardService.getBoard());
    }
}
