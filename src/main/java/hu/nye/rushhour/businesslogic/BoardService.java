package hu.nye.rushhour.businesslogic;

import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.Direction;
import hu.nye.rushhour.model.HeroCar;
import hu.nye.rushhour.model.Move;
import hu.nye.rushhour.model.ObstacleVehicle;
import hu.nye.rushhour.model.Orientation;
import hu.nye.rushhour.model.Position;
import hu.nye.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class BoardService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BoardService.class);

    private Board board;
    private final Random random;

    public BoardService(Board board) {
        this(board, new Random());
    }

    public BoardService(Board board, Random random) {
        this.board = board;
        this.random = random;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public boolean fits(Position p) {
        return p.getRow() >= 0 && p.getRow() < board.getRows()
                && p.getCol() >= 0 && p.getCol() < board.getCols();
    }


    private boolean canOccupy(Vehicle vehicle, Position cell) {
        return fits(cell) || isBeyondOwnExit(vehicle, cell);
    }

    private Position exitOf(Vehicle vehicle) {
        if (vehicle.getId() == 'A') {
            return board.getExitA();
        }
        if (vehicle.getId() == 'B') {
            return board.getExitB();
        }
        return null;
    }

    private boolean isBeyondOwnExit(Vehicle vehicle, Position cell) {
        Position exit = vehicle.isHero() ? exitOf(vehicle) : null;
        if (exit == null) {
            return false;
        }
        int reach = vehicle.getLength();
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            int col = cell.getCol();
            return cell.getRow() == exit.getRow()
                    && ((exit.getCol() == board.getCols() - 1
                    && col >= board.getCols() && col < board.getCols() + reach)
                    || (exit.getCol() == 0 && col < 0 && col >= -reach));
        }
        int row = cell.getRow();
        return cell.getCol() == exit.getCol()
                && ((exit.getRow() == board.getRows() - 1
                && row >= board.getRows() && row < board.getRows() + reach)
                || (exit.getRow() == 0 && row < 0 && row >= -reach));
    }

    private boolean hasLeftBoard(char heroId) {
        return board.getVehicleById(heroId)
                .map(v -> v.getOccupiedPositions().stream().noneMatch(this::fits))
                .orElse(false);
    }

    public boolean isEmptyExcluding(Position p, char excludedVehicleId) {
        for (Vehicle v : board.getVehicles()) {
            if (v.getId() != excludedVehicleId && v.getOccupiedPositions().contains(p)) {
                return false;
            }
        }
        return true;
    }

    public boolean isValidMove(Move move) {
        if (move.getSteps() <= 0) {
            return false;
        }
        Optional<Vehicle> optVehicle = board.getVehicleById(move.getVehicleId());
        if (optVehicle.isEmpty()) {
            return false;
        }
        Vehicle vehicle = optVehicle.get();
        if (!vehicle.canMoveIn(move.getDirection())) {
            return false;
        }

        for (int step = 1; step <= move.getSteps(); step++) {
            Position nextHead = new Position(vehicle.getPosition(), move.getDirection(), step);
            Vehicle simulated = vehicle.moveTo(nextHead);
            for (Position occupied : simulated.getOccupiedPositions()) {
                if (!canOccupy(vehicle, occupied) || !isEmptyExcluding(occupied, vehicle.getId())) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean doMove(Move move) {
        if (!isValidMove(move)) {
            LOGGER.warn("Ervenytelen lepesi kiserlet: {}", move);
            return false;
        }
        List<Vehicle> updatedVehicles = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            if (v.getId() == move.getVehicleId()) {
                Position newPos = new Position(v.getPosition(), move.getDirection(), move.getSteps());
                updatedVehicles.add(v.moveTo(newPos));
            } else {
                updatedVehicles.add(v);
            }
        }
        board = new Board(
                board.getRows(),
                board.getCols(),
                board.getExitA(),
                board.getExitB(),
                updatedVehicles,
                !board.isHumanOnMove()
        );
        LOGGER.info("Lepes vegrehajtva: {}", move);
        return true;
    }

    public List<Move> determinePossibleMovesForVehicle(char vehicleId) {
        List<Move> moves = new ArrayList<>();
        Optional<Vehicle> opt = board.getVehicleById(vehicleId);
        if (opt.isEmpty()) {
            return moves;
        }
        Vehicle v = opt.get();
        for (Direction dir : Direction.values()) {
            if (v.canMoveIn(dir)) {
                int step = 1;
                while (true) {
                    Move candidate = new Move(vehicleId, dir, step);
                    if (isValidMove(candidate)) {
                        moves.add(candidate);
                        step++;
                    } else {
                        break;
                    }
                }
            }
        }
        return moves;
    }

    public List<Move> determineAllPossibleMoves() {
        List<Move> allMoves = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            allMoves.addAll(determinePossibleMovesForVehicle(v.getId()));
        }
        return allMoves;
    }

    public Move doRandomMachineMove() {
        List<Vehicle> vehicles = new ArrayList<>(board.getVehicles());
        if (vehicles.isEmpty() || determineAllPossibleMoves().isEmpty()) {
            return null;
        }
        while (true) {
            Vehicle chosen = vehicles.get(random.nextInt(vehicles.size()));
            List<Move> possibleMoves = determinePossibleMovesForVehicle(chosen.getId());
            if (!possibleMoves.isEmpty()) {
                Move selectedMove = possibleMoves.get(random.nextInt(possibleMoves.size()));
                doMove(selectedMove);
                return selectedMove;
            }
        }
    }


    public boolean winHuman() {
        return hasLeftBoard('A');
    }


    public boolean winMachine() {
        return hasLeftBoard('B');
    }

    public static Board getEmptyBoard(int rows, int cols) {
        return new Board(
                rows,
                cols,
                new Position(2, cols - 1),
                new Position(3, 0),
                List.of(),
                true
        );
    }

    public static Board getStarterBoard() {
        List<Board> presetBoards = getPresetBoards();
        return presetBoards.get(new Random().nextInt(presetBoards.size()));
    }

    public static List<Board> getPresetBoards() {
        Board board1 = new Board(6, 12, new Position(2, 11), new Position(3, 0), List.of(
                new HeroCar('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                new HeroCar('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                new ObstacleVehicle('C', new Position(1, 4), 3, Orientation.VERTICAL),
                new ObstacleVehicle('D', new Position(2, 7), 2, Orientation.VERTICAL),
                new ObstacleVehicle('E', new Position(4, 3), 3, Orientation.HORIZONTAL)
        ), true);

        Board board2 = new Board(6, 12, new Position(1, 11), new Position(4, 0), List.of(
                new HeroCar('A', new Position(1, 0), 2, Orientation.HORIZONTAL),
                new HeroCar('B', new Position(4, 10), 2, Orientation.HORIZONTAL),
                new ObstacleVehicle('C', new Position(0, 3), 3, Orientation.VERTICAL),
                new ObstacleVehicle('D', new Position(2, 5), 3, Orientation.VERTICAL),
                new ObstacleVehicle('E', new Position(1, 8), 2, Orientation.VERTICAL),
                new ObstacleVehicle('F', new Position(3, 2), 2, Orientation.VERTICAL),
                new ObstacleVehicle('G', new Position(5, 4), 3, Orientation.HORIZONTAL)
        ), true);

        Board board3 = new Board(6, 12, new Position(0, 11), new Position(5, 0), List.of(
                new HeroCar('A', new Position(0, 1), 2, Orientation.HORIZONTAL),
                new HeroCar('B', new Position(5, 8), 2, Orientation.HORIZONTAL),
                new ObstacleVehicle('C', new Position(0, 4), 2, Orientation.VERTICAL),
                new ObstacleVehicle('D', new Position(0, 7), 3, Orientation.VERTICAL),
                new ObstacleVehicle('E', new Position(3, 3), 3, Orientation.VERTICAL),
                new ObstacleVehicle('F', new Position(4, 6), 2, Orientation.VERTICAL),
                new ObstacleVehicle('G', new Position(2, 1), 3, Orientation.HORIZONTAL)
        ), true);

        return List.of(board1, board2, board3);
    }

    public String renderBoard() {
        char[][] grid = new char[board.getRows()][board.getCols()];
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                grid[r][c] = '.';
            }
        }
        if (fits(board.getExitA())) {
            grid[board.getExitA().getRow()][board.getExitA().getCol()] = '>';
        }
        if (fits(board.getExitB())) {
            grid[board.getExitB().getRow()][board.getExitB().getCol()] = '<';
        }
        for (Vehicle v : board.getVehicles()) {
            for (Position p : v.getOccupiedPositions()) {
                if (fits(p)) {
                    grid[p.getRow()][p.getCol()] = v.getId();
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("   ");
        for (int c = 0; c < board.getCols(); c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append("\n");
        for (int r = 0; r < board.getRows(); r++) {
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < board.getCols(); c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}