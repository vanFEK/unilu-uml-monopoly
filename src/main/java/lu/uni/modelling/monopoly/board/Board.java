package lu.uni.modelling.monopoly.board;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.Square;

public class Board {

    public static final int SIZE = 40;

    private final List<Square> squares;
    private final List<ColorGroup> colorGroups;

    public Board(List<Square> squares, List<ColorGroup> colorGroups) {
        if (squares.size() != SIZE) {
            throw new IllegalArgumentException("A board needs exactly " + SIZE + " squares");
        }

        this.squares = List.copyOf(squares);
        this.colorGroups = List.copyOf(colorGroups);
    }

    public Square getSquare(int index) {
        return this.squares.get(Math.floorMod(index, SIZE));
    }

    public int getNextIndex(int from, int steps) {
        return Math.floorMod(from + steps, SIZE);
    }

    public JailSquare getJail() {
        return (JailSquare) this.squares.stream()
                .filter(square -> square instanceof JailSquare)
                .findFirst()
                .orElseThrow();
    }

    public List<OwnableSquare> getOwnableSquares() {
        List<OwnableSquare> ownable = new ArrayList<>();

        for (Square square : this.squares) {
            if (square instanceof OwnableSquare property) {
                ownable.add(property);
            }
        }

        return ownable;
    }

    public List<Square> getSquares() {
        return this.squares;
    }

    public List<ColorGroup> getColorGroups() {
        return this.colorGroups;
    }

    public int getSize() {
        return SIZE;
    }
}
