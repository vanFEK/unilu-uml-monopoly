package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public abstract class Square {

    private final int index;
    private final String name;

    protected Square(int index, String name) {
        this.index = index;
        this.name = name;
    }

    public abstract void onLand(Player player, MonopolyGame game);

    public void onPass(Player player, MonopolyGame game) {
    }

    public int getIndex() {
        return this.index;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
