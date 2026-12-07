package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class TaxSquare extends ActionSquare {

    private final int amount;

    public TaxSquare(int index, String name, int amount) {
        super(index, name, "Pay $" + amount);
        this.amount = amount;
    }

    @Override
    protected void performAction(Player player, MonopolyGame game) {
        game.log(player.getName() + " pays $" + this.amount + " " + this.getName() + ".");
        player.payBank(this.amount);
    }

    public int getAmount() {
        return this.amount;
    }
}
