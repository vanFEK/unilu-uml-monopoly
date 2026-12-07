package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class MoveStepsCard extends Card {

    private final int steps;

    public MoveStepsCard(String description, int steps) {
        super(description);
        this.steps = steps;
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        player.moveBy(this.steps);
        game.landOn(player);
    }

    public int getSteps() {
        return this.steps;
    }
}
