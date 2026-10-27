package hu.nye.rushhour.model;

import hu.nye.rushhour.businesslogic.BoardService;

public class GameState {
    private GamePhase phase = GamePhase.SETUP;
    private String playerName = "Player";
    private BoardService boardService;
    private boolean exitRequested = false;

    public GameState(BoardService boardService) {
        this.boardService = boardService;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public BoardService getBoardService() {
        return boardService;
    }

    public void setBoardService(BoardService boardService) {
        this.boardService = boardService;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void setExitRequested(boolean exitRequested) {
        this.exitRequested = exitRequested;
    }
}