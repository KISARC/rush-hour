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

    @Test
    void testValidHorizontalLongMove() {
        Move move = new Move('A', Direction.RIGHT, 2);
        assertTrue(boardService.isValidMove(move));
        assertTrue(boardService.doMove(move));
        assertEquals(new Position(2, 3), boardService.getBoard().getVehicleById('A').get().getPosition());
    }

    @Test
    void testInvalidDirectionAndCollisionAndOutOfBounds() {
        assertFalse(boardService.doMove(new Move('A', Direction.UP, 1)));
        assertFalse(boardService.doMove(new Move('A', Direction.RIGHT, 0)));
        assertFalse(boardService.doMove(new Move('Z', Direction.RIGHT, 1)));
        assertFalse(boardService.doMove(new Move('A', Direction.LEFT, 5)));
        assertFalse(boardService.doMove(new Move('A', Direction.RIGHT, 5)));
    }

    @Test
    void testWinHumanAndWinMachine() {
        Board nearWinBoard = new Board(
                6, 12,
                new Position(2, 11),
                new Position(3, 0),
                List.of(
                        new HeroCar('A', new Position(2, 8), 2, Orientation.HORIZONTAL),
                        new HeroCar('B', new Position(3, 1), 2, Orientation.HORIZONTAL)
                ),
                true
        );
        BoardService service = new BoardService(nearWinBoard);
        assertFalse(service.winHuman());
        assertTrue(service.doMove(new Move('A', Direction.RIGHT, 2)));
        assertTrue(service.winHuman());

        assertFalse(service.winMachine());
        assertTrue(service.doMove(new Move('B', Direction.LEFT, 1)));
        assertTrue(service.winMachine());
    }

    @Test
    void testDoRandomMachineMoveWithMockito() {
        when(mockRandom.nextInt(anyInt())).thenReturn(0);
        Move aiMove = boardService.doRandomMachineMove();
        assertNotNull(aiMove);
    }

    @Test
    void testEmptyBoardAndRender() {
        Board empty = BoardService.getEmptyBoard(6, 12);
        BoardService emptyService = new BoardService(empty);
        assertNull(emptyService.doRandomMachineMove());
        String rendered = boardService.renderBoard();
        assertTrue(rendered.contains("A"));
        assertTrue(rendered.contains(">"));
    }

    @Test
    void testVerticalVehicleMovement() {
        ObstacleVehicle v = new ObstacleVehicle('V', new Position(2, 2), 2, Orientation.VERTICAL);
        Board b = new Board(6, 6, new Position(0, 5), new Position(5, 0), List.of(v), true);
        BoardService bs = new BoardService(b);
        assertTrue(bs.doMove(new Move('V', Direction.UP, 1)));
        assertTrue(bs.doMove(new Move('V', Direction.DOWN, 2)));
        assertFalse(bs.doMove(new Move('V', Direction.LEFT, 1)));
    }
}