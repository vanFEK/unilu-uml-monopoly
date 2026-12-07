package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class FinancialCard extends Card {

    private final int amount;

    public FinancialCard(String description, int amount) {
        super(description);
        this.amount = amount;
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        if (this.amount >= 0) {
            game.getBank().pay(player, this.amount);
            game.log(player.getName() + " receives $" + this.amount + ".");
            return;
        }

        game.log(player.getName() + " pays $" + -this.amount + " to the bank.");
        player.payBank(-this.amount);
    }

    public int getAmount() {
        return this.amount;
    }
}
