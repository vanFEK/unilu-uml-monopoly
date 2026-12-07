package lu.uni.modelling.monopoly.game;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.card.GetOutOfJailCard;
import lu.uni.modelling.monopoly.player.Player;

public class Trade {

    private final Player proposer;
    private final Player receiver;
    private final MonopolyGame game;
    private final List<OwnableSquare> offeredProperties = new ArrayList<>();
    private final List<OwnableSquare> requestedProperties = new ArrayList<>();
    private final List<GetOutOfJailCard> offeredCards = new ArrayList<>();
    private final List<GetOutOfJailCard> requestedCards = new ArrayList<>();
    private int offeredMoney;
    private int requestedMoney;
    private TradeStatus status = TradeStatus.PENDING;

    public Trade(Player proposer, Player receiver,
                 MonopolyGame game) {
        this.proposer = proposer;
        this.receiver = receiver;
        this.game = game;
    }

    public void addOffered(OwnableSquare property) {
        this.offeredProperties.add(property);
    }

    public void addRequested(OwnableSquare property) {
        this.requestedProperties.add(property);
    }

    public void addOfferedCard(GetOutOfJailCard card) {
        this.offeredCards.add(card);
    }

    public void addRequestedCard(GetOutOfJailCard card) {
        this.requestedCards.add(card);
    }

    public void setOfferedMoney(int offeredMoney) {
        this.offeredMoney = offeredMoney;
    }

    public void setRequestedMoney(int requestedMoney) {
        this.requestedMoney = requestedMoney;
    }

    public String validate() {
        if (this.isEmpty()) {
            return "The offer is empty.";
        }

        if (this.offeredMoney < 0 || this.requestedMoney < 0) {
            return "Money amounts cannot be negative.";
        }

        if (!this.proposer.canAfford(this.offeredMoney)) {
            return this.proposer.getName() + " does not have $" + this.offeredMoney + ".";
        }

        if (!this.receiver.canAfford(this.requestedMoney)) {
            return this.receiver.getName() + " does not have $" + this.requestedMoney + ".";
        }

        String error = this.checkProperties(this.offeredProperties, this.proposer);

        if (error != null) {
            return error;
        }

        return this.checkProperties(this.requestedProperties, this.receiver);
    }

    public void accept() {
        this.status = TradeStatus.ACCEPTED;
        this.execute();
    }

    public void reject() {
        this.status = TradeStatus.REJECTED;
    }

    private void execute() {
        this.proposer.deduct(this.offeredMoney);
        this.receiver.receive(this.offeredMoney);
        this.receiver.deduct(this.requestedMoney);
        this.proposer.receive(this.requestedMoney);

        this.transfer(this.offeredProperties, this.proposer, this.receiver);
        this.transfer(this.requestedProperties, this.receiver, this.proposer);

        for (GetOutOfJailCard card : this.offeredCards) {
            this.proposer.transferJailCard(card, this.receiver);
        }

        for (GetOutOfJailCard card : this.requestedCards) {
            this.receiver.transferJailCard(card, this.proposer);
        }

        this.game.stateChanged();
    }

    private void transfer(List<OwnableSquare> properties, Player from, Player to) {
        for (OwnableSquare property : properties) {
            from.transferProperty(property, to);

            if (property.isMortgaged()) {
                int interest = property.getMortgageValue() * OwnableSquare.MORTGAGE_INTEREST_PERCENT / 100;
                this.game.log(to.getName() + " pays $" + interest + " interest for mortgaged " + property.getName() + ".");
                to.payBank(interest);
            }
        }
    }

    private String checkProperties(List<OwnableSquare> properties, Player owner) {
        for (OwnableSquare property : properties) {
            if (property.getOwner() != owner) {
                return property.getName() + " does not belong to " + owner.getName() + ".";
            }

            if (property instanceof StreetProperty street && street.getColorGroup().hasBuildings()) {
                return "Sell the buildings of the " + street.getColorGroup().getColor() + " group first.";
            }
        }

        return null;
    }

    public boolean isEmpty() {
        return this.offeredProperties.isEmpty() && this.requestedProperties.isEmpty()
                && this.offeredCards.isEmpty() && this.requestedCards.isEmpty()
                && this.offeredMoney == 0 && this.requestedMoney == 0;
    }

    public String describe() {
        return this.proposer.getName() + " offers " + this.side(this.offeredProperties, this.offeredMoney, this.offeredCards)
                + " for " + this.side(this.requestedProperties, this.requestedMoney, this.requestedCards)
                + " from " + this.receiver.getName();
    }

    private String side(List<OwnableSquare> properties, int money,
                        List<GetOutOfJailCard> cards) {
        List<String> parts = new ArrayList<>();

        for (OwnableSquare property : properties) {
            parts.add(property.getName());
        }

        if (money > 0) {
            parts.add("$" + money);
        }

        if (!cards.isEmpty()) {
            parts.add(cards.size() + " jail card(s)");
        }

        if (parts.isEmpty()) {
            return "nothing";
        }

        return String.join(", ", parts);
    }

    public Player getProposer() {
        return this.proposer;
    }

    public Player getReceiver() {
        return this.receiver;
    }

    public List<OwnableSquare> getOfferedProperties() {
        return List.copyOf(this.offeredProperties);
    }

    public List<OwnableSquare> getRequestedProperties() {
        return List.copyOf(this.requestedProperties);
    }

    public int getOfferedMoney() {
        return this.offeredMoney;
    }

    public int getRequestedMoney() {
        return this.requestedMoney;
    }

    public TradeStatus getStatus() {
        return this.status;
    }
}
