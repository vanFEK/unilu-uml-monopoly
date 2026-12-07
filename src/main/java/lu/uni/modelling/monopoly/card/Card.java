package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public abstract class Card {

    private final String description;

    protected Card(String description) {
        this.description = description;
    }

    public abstract void apply(Player player, MonopolyGame game);

    public String getDescription() {
        return this.description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}
