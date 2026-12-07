package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class BirthdayCard extends Card {

    private final int amountPerPlayer;

    public BirthdayCard(String description, int amountPerPlayer) {
        super(description);
        this.amountPerPlayer = amountPerPlayer;
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        for (Player other : game.getActivePlayers()) {
            if (other == player || player.isBankrupt()) {
                continue;
            }

            if (this.amountPerPlayer >= 0) {
                game.log(other.getName() + " pays $" + this.amountPerPlayer + " to " + player.getName() + ".");
                other.pay(this.amountPerPlayer, player);
            } else {
                game.log(player.getName() + " pays $" + -this.amountPerPlayer + " to " + other.getName() + ".");
                player.pay(-this.amountPerPlayer, other);
            }
        }
    }

    public int getAmountPerPlayer() {
        return this.amountPerPlayer;
    }
}
