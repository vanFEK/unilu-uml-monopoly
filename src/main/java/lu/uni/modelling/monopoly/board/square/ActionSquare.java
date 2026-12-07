package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public abstract class ActionSquare extends Square {

    private final String description;

    protected ActionSquare(int index, String name, String description) {
        super(index, name);
        this.description = description;
    }

    @Override
    public void onLand(Player player, MonopolyGame game) {
        this.performAction(player, game);
    }

    protected abstract void performAction(Player player, MonopolyGame game);

    public String getDescription() {
        return this.description;
    }
}
