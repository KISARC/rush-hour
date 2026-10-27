package hu.nye.rushhour;

import hu.nye.rushhour.businesslogic.BoardService;
import hu.nye.rushhour.command.CommandRegistry;
import hu.nye.rushhour.model.Board;
import hu.nye.rushhour.model.GameState;
import hu.nye.rushhour.persistence.DbInit;
import hu.nye.rushhour.persistence.FileService;
import hu.nye.rushhour.persistence.HighScoreRepository;

public class Main {
    private static final String DB_URL = "jdbc:h2:./rushhour_db";

    public static void main(String[] args) {
        DbInit dbInit = new DbInit(DB_URL);
        dbInit.initDatabase();

        HighScoreRepository highScoreRepository = new HighScoreRepository(DB_URL);
        FileService fileService = new FileService();

        Board initialBoard;
        if (args.length > 0) {
            initialBoard = fileService.loadInitialBoard(args[0]);
        } else {
            initialBoard = fileService.loadRandomBoard();
        }

        BoardService boardService = new BoardService(initialBoard);
        GameState gameState = new GameState(boardService);
        CommandRegistry commandRegistry = new CommandRegistry(fileService, highScoreRepository);

        GameEngine engine = new GameEngine(gameState, commandRegistry, highScoreRepository);
        engine.start();
    }
}