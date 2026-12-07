package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public abstract class OwnableSquare extends Square {

    public static final int MORTGAGE_DIVISOR = 2;
    public static final int MORTGAGE_INTEREST_PERCENT = 10;

    private final int price;
    private boolean mortgaged;
    private Player owner;

    protected OwnableSquare(int index, String name, int price) {
        super(index, name);
        this.price = price;
    }

    public abstract int calculateRent(int diceTotal);

    @Override
    public void onLand(Player player, MonopolyGame game) {
        if (!this.isOwned()) {
            game.offerPurchase(player, this);
            return;
        }

        if (this.owner == player) {
            game.log(player.getName() + " owns " + this.getName() + ", nothing to pay.");
            return;
        }

        if (this.mortgaged) {
            game.log(this.getName() + " is mortgaged, no rent is due.");
            return;
        }

        int rent = this.calculateRent(game.getDice().getTotal());
        game.log(player.getName() + " pays $" + rent + " rent to " + this.owner.getName()
                + " for " + this.getName() + ".");
        player.pay(rent, this.owner);
    }

    public boolean isOwned() {
        return this.owner != null;
    }

    public int getMortgageValue() {
        return this.price / MORTGAGE_DIVISOR;
    }

    public int getUnmortgageCost() {
        return this.getMortgageValue() + this.getMortgageValue() * MORTGAGE_INTEREST_PERCENT / 100;
    }

    public int mortgage() {
        this.mortgaged = true;

        return this.getMortgageValue();
    }

    public int unmortgage() {
        this.mortgaged = false;

        return this.getUnmortgageCost();
    }

    public int getPrice() {
        return this.price;
    }

    public boolean isMortgaged() {
        return this.mortgaged;
    }

    public Player getOwner() {
        return this.owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
    }

    public void reset() {
        this.owner = null;
        this.mortgaged = false;
    }
}
