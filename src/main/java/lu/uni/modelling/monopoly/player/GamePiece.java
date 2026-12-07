package lu.uni.modelling.monopoly.player;

import lu.uni.modelling.monopoly.board.square.Square;

public class GamePiece {

    private final TokenType token;
    private Square square;

    public GamePiece(TokenType token, Square square) {
        this.token = token;
        this.square = square;
    }

    public void moveTo(Square square) {
        this.square = square;
    }

    public Square getSquare() {
        return this.square;
    }

    public TokenType getToken() {
        return this.token;
    }
}
