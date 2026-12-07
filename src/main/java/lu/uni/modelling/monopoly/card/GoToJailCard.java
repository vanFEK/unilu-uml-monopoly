package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class GoToJailCard extends Card {

    public GoToJailCard() {
        super("Go directly to jail. Do not pass GO, do not collect $200.");
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        player.goToJail();
    }
}
