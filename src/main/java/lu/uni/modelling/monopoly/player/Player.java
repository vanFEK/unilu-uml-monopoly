package lu.uni.modelling.monopoly.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import lu.uni.modelling.monopoly.board.Board;
import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.board.upgrade.Upgrade;
import lu.uni.modelling.monopoly.board.upgrade.UpgradeType;
import lu.uni.modelling.monopoly.card.GetOutOfJailCard;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.game.Bank;
import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;

public class Player {

    public static final int START_MONEY = 1500;
    public static final int SELL_BACK_DIVISOR = 2;

    private final String name;
    private final GamePiece piece;
    private final PlayerController controller;
    private final MonopolyGame game;
    private final List<OwnableSquare> properties = new ArrayList<>();
    private final List<GetOutOfJailCard> jailCards = new ArrayList<>();
    private int money = START_MONEY;
    private boolean inJail;
    private int jailTurns;
    private boolean bankrupt;

    public Player(String name, TokenType token,
                  PlayerController controller, MonopolyGame game) {
        this.name = name;
        this.controller = controller;
        this.game = game;
        this.piece = new GamePiece(token, game.getBoard().getSquare(0));
    }

    public int rollDice(Dice dice) {
        int total = dice.roll();
        this.game.diceRolled(this);

        return total;
    }

    public void moveBy(int steps) {
        int from = this.getPosition();
        int to = this.board().getNextIndex(from, steps);
        boolean passedGo = steps > 0 && from + steps >= this.board().getSize();
        this.place(to);
        this.game.log(this.name + " moves to " + this.piece.getSquare().getName() + ".");
        this.game.playerMoved(this, from, to, steps > 0 ? 1 : -1);

        if (passedGo) {
            this.board().getSquare(0).onPass(this, this.game);
        }
    }

    public void moveTo(int index, boolean collectGo) {
        int from = this.getPosition();
        this.place(index);
        this.game.log(this.name + " moves to " + this.piece.getSquare().getName() + ".");
        this.game.playerMoved(this, from, index, 1);

        if (collectGo && from != index && (index < from || index == 0)) {
            this.board().getSquare(0).onPass(this, this.game);
        }
    }

    public boolean pay(int amount, Player receiver) {
        if (!this.canAfford(amount)) {
            this.liquidateFor(amount);
        }

        if (!this.canAfford(amount)) {
            this.declareBankruptcy(receiver);

            return false;
        }

        this.money -= amount;
        receiver.receive(amount);
        this.game.stateChanged();

        return true;
    }

    public boolean payBank(int amount) {
        if (!this.canAfford(amount)) {
            this.liquidateFor(amount);
        }

        if (!this.canAfford(amount)) {
            this.declareBankruptcy(null);

            return false;
        }

        this.bank().collect(this, amount);
        this.game.stateChanged();

        return true;
    }

    public void receive(int amount) {
        this.money += amount;
    }

    public void deduct(int amount) {
        this.money -= amount;
    }

    public boolean canAfford(int amount) {
        return this.money >= amount;
    }

    public boolean buyProperty(OwnableSquare property) {
        return this.buyProperty(property, property.getPrice());
    }

    public boolean buyProperty(OwnableSquare property, int price) {
        if (property.isOwned() || !this.canAfford(price)) {
            return false;
        }

        this.bank().collect(this, price);
        property.setOwner(this);
        this.properties.add(property);
        this.properties.sort(Comparator.comparingInt(OwnableSquare::getIndex));
        this.game.log(this.name + " buys " + property.getName() + " for $" + price + ".");
        this.game.stateChanged();

        return true;
    }

    public boolean buildUpgrade(StreetProperty street) {
        if (street.getOwner() != this || !street.canBuild() || !this.canAfford(street.getHouseCost())) {
            return false;
        }

        boolean buildsHotel = street.getLevel() == StreetProperty.MAX_HOUSES;
        Upgrade upgrade = this.bank().takeUpgrade(buildsHotel ? UpgradeType.HOTEL : UpgradeType.HOUSE);

        if (upgrade == null) {
            return false;
        }

        if (buildsHotel) {
            for (Upgrade house : street.removeAllUpgrades()) {
                this.bank().returnUpgrade(house);
            }
        }

        street.addUpgrade(upgrade);
        this.bank().collect(this, street.getHouseCost());
        this.game.log(this.name + " builds a " + (buildsHotel ? "hotel" : "house") + " on " + street.getName()
                + " for $" + street.getHouseCost() + ".");
        this.game.stateChanged();

        return true;
    }

    public boolean sellUpgrade(StreetProperty street) {
        if (street.getOwner() != this || !street.canSell()) {
            return false;
        }

        if (street.hasHotel()) {
            if (this.bank().getAvailableHouses() < StreetProperty.MAX_HOUSES) {
                return false;
            }

            this.bank().returnUpgrade(street.removeUpgrade());

            for (int i = 0; i < StreetProperty.MAX_HOUSES; i++) {
                street.addUpgrade(this.bank().takeUpgrade(UpgradeType.HOUSE));
            }
        } else {
            this.bank().returnUpgrade(street.removeUpgrade());
        }

        int refund = street.getHouseCost() / SELL_BACK_DIVISOR;
        this.bank().pay(this, refund);
        this.game.log(this.name + " sells a building on " + street.getName() + " for $" + refund + ".");
        this.game.stateChanged();

        return true;
    }

    public boolean mortgage(OwnableSquare property) {
        if (property.getOwner() != this || property.isMortgaged()) {
            return false;
        }

        if (property instanceof StreetProperty street && street.getColorGroup().hasBuildings()) {
            return false;
        }

        int value = property.mortgage();
        this.bank().pay(this, value);
        this.game.log(this.name + " mortgages " + property.getName() + " for $" + value + ".");
        this.game.stateChanged();

        return true;
    }

    public boolean unmortgage(OwnableSquare property) {
        if (property.getOwner() != this || !property.isMortgaged()
                || !this.canAfford(property.getUnmortgageCost())) {
            return false;
        }

        int cost = property.unmortgage();
        this.bank().collect(this, cost);
        this.game.log(this.name + " unmortgages " + property.getName() + " for $" + cost + ".");
        this.game.stateChanged();

        return true;
    }

    public Trade proposeTrade(Player receiver) {
        return new Trade(this, receiver, this.game);
    }

    public void goToJail() {
        JailSquare jail = this.board().getJail();
        int from = this.getPosition();
        this.place(jail.getIndex());
        this.inJail = true;
        this.jailTurns = 0;
        this.game.log(this.name + " goes directly to jail.");
        this.game.playerMoved(this, from, jail.getIndex(), 0);
        this.game.stateChanged();
    }

    public boolean payBail() {
        JailSquare jail = this.board().getJail();
        this.game.log(this.name + " pays $" + jail.getBail() + " bail.");

        if (!this.payBank(jail.getBail())) {
            return false;
        }

        jail.release(this, this.game);

        return true;
    }

    public boolean useJailCard() {
        if (this.jailCards.isEmpty()) {
            return false;
        }

        GetOutOfJailCard card = this.jailCards.remove(0);
        card.getOrigin().putBack(card);
        this.game.log(this.name + " uses a Get Out of Jail Free card.");
        this.board().getJail().release(this, this.game);

        return true;
    }

    public void declareBankruptcy(Player creditor) {
        String receiverName = creditor == null ? "the bank" : creditor.getName();
        this.game.log(this.name + " cannot pay and declares bankruptcy. Assets go to " + receiverName + ".");

        for (OwnableSquare property : this.properties) {
            if (property instanceof StreetProperty street) {
                for (Upgrade upgrade : street.removeAllUpgrades()) {
                    this.bank().returnUpgrade(upgrade);
                    this.money += street.getHouseCost() / SELL_BACK_DIVISOR;
                }
            }
        }

        if (creditor != null) {
            creditor.receive(Math.max(this.money, 0));

            for (OwnableSquare property : this.properties) {
                property.setOwner(creditor);
                creditor.properties.add(property);
            }

            creditor.properties.sort(Comparator.comparingInt(OwnableSquare::getIndex));
            creditor.jailCards.addAll(this.jailCards);
        } else {
            for (OwnableSquare property : this.properties) {
                property.reset();
            }

            for (GetOutOfJailCard card : this.jailCards) {
                card.getOrigin().putBack(card);
            }
        }

        this.properties.clear();
        this.jailCards.clear();
        this.money = 0;
        this.inJail = false;
        this.bankrupt = true;
        this.game.stateChanged();
    }

    public int getNetWorth() {
        int worth = this.money;

        for (OwnableSquare property : this.properties) {
            worth += property.isMortgaged() ? property.getMortgageValue() : property.getPrice();

            if (property instanceof StreetProperty street) {
                worth += street.getLevel() * street.getHouseCost();
            }
        }

        return worth;
    }

    public int getLiquidationValue() {
        int value = this.money;

        for (OwnableSquare property : this.properties) {
            if (!property.isMortgaged()) {
                value += property.getMortgageValue();
            }

            if (property instanceof StreetProperty street) {
                value += street.getLevel() * street.getHouseCost() / SELL_BACK_DIVISOR;
            }
        }

        return value;
    }

    public void liquidateFor(int amount) {
        if (this.getLiquidationValue() < amount) {
            return;
        }

        while (this.money < amount) {
            Optional<StreetProperty> toSell = this.properties.stream()
                    .filter(property -> property instanceof StreetProperty)
                    .map(property -> (StreetProperty) property)
                    .filter(StreetProperty::canSell)
                    .max(Comparator.comparingInt(StreetProperty::getLevel));

            if (toSell.isPresent() && this.sellUpgrade(toSell.get())) {
                continue;
            }

            Optional<OwnableSquare> toMortgage = this.properties.stream()
                    .filter(property -> !property.isMortgaged())
                    .filter(property -> !(property instanceof StreetProperty street)
                            || !street.getColorGroup().hasBuildings())
                    .findFirst();

            if (toMortgage.isPresent() && this.mortgage(toMortgage.get())) {
                continue;
            }

            return;
        }
    }

    public void addJailCard(GetOutOfJailCard card) {
        this.jailCards.add(card);
    }

    public void place(int index) {
        this.piece.moveTo(this.board().getSquare(index));
    }

    public int getPosition() {
        return this.piece.getSquare().getIndex();
    }

    private Board board() {
        return this.game.getBoard();
    }

    private Bank bank() {
        return this.game.getBank();
    }

    public String getName() {
        return this.name;
    }

    public int getMoney() {
        return this.money;
    }

    public boolean isInJail() {
        return this.inJail;
    }

    public void setInJail(boolean inJail) {
        this.inJail = inJail;
        this.jailTurns = 0;
    }

    public int getJailTurns() {
        return this.jailTurns;
    }

    public void addJailTurn() {
        this.jailTurns++;
    }

    public boolean isBankrupt() {
        return this.bankrupt;
    }

    public GamePiece getPiece() {
        return this.piece;
    }

    public TokenType getToken() {
        return this.piece.getToken();
    }

    public PlayerController getController() {
        return this.controller;
    }

    public List<OwnableSquare> getProperties() {
        return List.copyOf(this.properties);
    }

    public List<GetOutOfJailCard> getJailCards() {
        return List.copyOf(this.jailCards);
    }

    public void transferProperty(OwnableSquare property, Player receiver) {
        this.properties.remove(property);
        property.setOwner(receiver);
        receiver.properties.add(property);
        receiver.properties.sort(Comparator.comparingInt(OwnableSquare::getIndex));
    }

    public void transferJailCard(GetOutOfJailCard card, Player receiver) {
        this.jailCards.remove(card);
        receiver.jailCards.add(card);
    }

    @Override
    public String toString() {
        return this.name;
    }
}
