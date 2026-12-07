package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class MoveToPlaceCard extends Card {

    private final int targetIndex;
    private final boolean collectGo;

    public MoveToPlaceCard(String description, int targetIndex) {
        this(description, targetIndex, true);
    }

    public MoveToPlaceCard(String description, int targetIndex, boolean collectGo) {
        super(description);
        this.targetIndex = targetIndex;
        this.collectGo = collectGo;
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        player.moveTo(this.targetIndex, this.collectGo);
        game.landOn(player);
    }

    public int getTargetIndex() {
        return this.targetIndex;
    }
}
