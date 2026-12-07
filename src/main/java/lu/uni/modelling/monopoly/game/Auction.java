package lu.uni.modelling.monopoly.game;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.player.Player;

public class Auction {

    private final OwnableSquare property;
    private final List<Player> bidders;
    private int highestBid;
    private Player highestBidder;
    private boolean finished;

    public Auction(OwnableSquare property, List<Player> bidders) {
        this.property = property;
        this.bidders = new ArrayList<>(bidders);
    }

    public boolean placeBid(Player player, int amount) {
        if (this.finished || !this.bidders.contains(player)) {
            return false;
        }

        if (amount <= this.highestBid || !player.canAfford(amount)) {
            return false;
        }

        this.highestBid = amount;
        this.highestBidder = player;

        return true;
    }

    public void withdraw(Player player) {
        this.bidders.remove(player);
    }

    public boolean isFinished() {
        if (this.finished || this.bidders.isEmpty()) {
            return true;
        }

        return this.bidders.size() == 1 && this.bidders.get(0) == this.highestBidder;
    }

    public Player finish() {
        this.finished = true;

        if (this.highestBidder == null) {
            return null;
        }

        this.highestBidder.buyProperty(this.property, this.highestBid);

        return this.highestBidder;
    }

    public List<Player> getBidders() {
        return List.copyOf(this.bidders);
    }

    public OwnableSquare getProperty() {
        return this.property;
    }

    public int getHighestBid() {
        return this.highestBid;
    }

    public Player getHighestBidder() {
        return this.highestBidder;
    }
}
