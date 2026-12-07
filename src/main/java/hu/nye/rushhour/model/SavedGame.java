package hu.nye.rushhour.model;

import java.util.Objects;


public final class SavedGame {
    private final Board board;
    private final String playerName;

    public SavedGame(Board board, String playerName) {
        this.board = board;
        this.playerName = playerName;
    }

    public Board getBoard() {
        return board;
    }

    public String getPlayerName() {
        return playerName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SavedGame that = (SavedGame) o;
        return Objects.equals(board, that.board) && Objects.equals(playerName, that.playerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(board, playerName);
    }

    @Override
    public String toString() {
        return "SavedGame{playerName=" + playerName + ", board=" + board + "}";
    }
}
