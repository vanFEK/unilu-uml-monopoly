package lu.uni.modelling.monopoly.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import lu.uni.modelling.monopoly.board.Board;
import lu.uni.modelling.monopoly.board.BoardFactory;
import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.card.CardDeck;
import lu.uni.modelling.monopoly.card.CardFactory;
import lu.uni.modelling.monopoly.control.GameListener;
import lu.uni.modelling.monopoly.control.JailChoice;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.player.Player;
import lu.uni.modelling.monopoly.player.TokenType;

public class MonopolyGame {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 8;

    private final Board board;
    private final Dice dice;
    private final Bank bank = new Bank();
    private final CardDeck communityChest;
    private final CardDeck chance;
    private final List<Player> players = new ArrayList<>();
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();
    private GameState state = GameState.SETUP;
    private int currentPlayerIndex = 0;
    private Turn currentTurn;
    private Auction auction;
    private Player winner;
    private int roundsPlayed;
    private int maxRounds;

    public MonopolyGame() {
        this(new Dice(), new Random());
    }

    public MonopolyGame(Dice dice, Random random) {
        this.dice = dice;
        this.communityChest = CardFactory.createCommunityChest();
        this.chance = CardFactory.createChance();
        this.communityChest.shuffle(random);
        this.chance.shuffle(random);
        this.board = BoardFactory.createStandardBoard(this.communityChest, this.chance);
    }

    public Player addPlayer(String name, TokenType token, PlayerController controller) {
        if (this.state != GameState.SETUP) {
            throw new IllegalStateException("Players can only join before the game starts.");
        }

        if (this.players.size() >= MAX_PLAYERS) {
            throw new IllegalStateException("A game has at most " + MAX_PLAYERS + " players.");
        }

        boolean taken = this.players.stream()
                .anyMatch(player -> player.getToken() == token || player.getName().equalsIgnoreCase(name));

        if (name == null || name.isBlank() || taken) {
            throw new IllegalArgumentException("The name is empty or the name/token is already used.");
        }

        Player player = new Player(name.trim(), token, controller, this);
        this.players.add(player);
        this.log(player.getName() + " joins the game with the " + token.getLabel() + ".");

        return player;
    }

    public void start() {
        if (this.players.size() < MIN_PLAYERS) {
            throw new IllegalStateException("At least " + MIN_PLAYERS + " players are needed.");
        }

        Map<Player, Integer> openingRolls = new HashMap<>();

        for (Player player : this.players) {
            openingRolls.put(player, this.dice.roll());
            this.log(player.getName() + " rolls " + openingRolls.get(player) + " for the turn order.");
        }

        this.players.sort(Comparator.comparingInt((Player player) -> openingRolls.get(player)).reversed());
        this.state = GameState.RUNNING;
        this.currentPlayerIndex = 0;
        this.log("Turn order: " + String.join(" -> ", this.players.stream().map(Player::getName).toList()) + ".");
        this.stateChanged();
    }

    public void play() {
        while (this.state == GameState.RUNNING) {
            this.playTurn();

            if (this.state == GameState.RUNNING && this.maxRounds > 0 && this.roundsPlayed >= this.maxRounds) {
                this.log("The round limit of " + this.maxRounds + " is reached.");
                this.endGame(this.richestPlayer());
            }
        }
    }

    public void playTurn() {
        Player player = this.getCurrentPlayer();
        this.currentTurn = new Turn(player, this);
        this.log("");
        this.log("=== " + player.getName() + "'s turn ($" + player.getMoney() + ", on "
                + player.getPiece().getSquare().getName() + ") ===");
        this.stateChanged();

        boolean rollsNormally = true;

        if (player.isInJail()) {
            rollsNormally = this.handleJail(player);
        }

        if (rollsNormally) {
            do {
                player.getController().waitForRoll(player, this);
                this.currentTurn.rollAndMove();

                if (!player.isInJail()) {
                    this.landOn(player);
                }

                if (!player.isBankrupt()) {
                    player.getController().manageTurn(player, this);
                }

                if (this.currentTurn.canRollAgain()) {
                    this.log(player.getName() + " rolled a double and rolls again.");
                }
            } while (this.currentTurn.canRollAgain());
        }

        this.currentTurn.end();
        this.currentTurn = null;

        Player sole = this.checkWinner();

        if (sole != null) {
            this.endGame(sole);
            return;
        }

        this.nextPlayer();
    }

    private boolean handleJail(Player player) {
        JailSquare jail = this.board.getJail();
        JailChoice choice = player.getController().chooseJailAction(player, this);

        if (choice == JailChoice.USE_CARD && player.useJailCard()) {
            return true;
        }

        if (choice == JailChoice.PAY_BAIL) {
            return player.payBail();
        }

        player.getController().waitForRoll(player, this);
        int total = player.rollDice(this.dice);

        if (this.dice.isDouble()) {
            this.log(player.getName() + " rolls a double and leaves jail.");
            jail.release(player, this);
            this.moveAndLand(player, total);

            return false;
        }

        player.addJailTurn();

        if (player.getJailTurns() >= jail.getMaxTurnsInJail()) {
            this.log(player.getName() + " failed for the third time and must pay the bail.");

            if (player.payBail()) {
                this.moveAndLand(player, total);
            }

            return false;
        }

        this.log(player.getName() + " stays in jail (attempt " + player.getJailTurns() + " of "
                + jail.getMaxTurnsInJail() + ").");
        player.getController().manageTurn(player, this);

        return false;
    }

    private void moveAndLand(Player player, int total) {
        player.moveTo(this.board.getNextIndex(player.getPosition(), total), true);
        this.landOn(player);

        if (!player.isBankrupt()) {
            player.getController().manageTurn(player, this);
        }
    }

    public void landOn(Player player) {
        player.getPiece().getSquare().onLand(player, this);
        this.stateChanged();
    }

    public void offerPurchase(Player player, OwnableSquare property) {
        boolean wantsToBuy = player.canAfford(property.getPrice())
                && player.getController().wantsToBuy(player, property, this);

        if (wantsToBuy && player.buyProperty(property)) {
            return;
        }

        this.log(player.getName() + " does not buy " + property.getName() + ".");
        this.startAuction(property);
    }

    public Auction startAuction(OwnableSquare property) {
        this.auction = new Auction(property, this.getActivePlayers());
        this.log("Auction for " + property.getName() + " (printed price $" + property.getPrice() + ").");

        while (!this.auction.isFinished()) {
            for (Player bidder : this.auction.getBidders()) {
                if (this.auction.isFinished()) {
                    break;
                }

                if (bidder == this.auction.getHighestBidder()) {
                    continue;
                }

                int bid = bidder.getController().askBid(bidder, property,
                        this.auction.getHighestBid(), this);

                if (bid > 0 && this.auction.placeBid(bidder, bid)) {
                    this.log(bidder.getName() + " bids $" + bid + ".");
                } else {
                    this.auction.withdraw(bidder);
                    this.log(bidder.getName() + " withdraws from the auction.");
                }
            }
        }

        Player buyer = this.auction.finish();

        if (buyer == null) {
            this.log("Nobody bid, " + property.getName() + " stays with the bank.");
        }

        Auction finished = this.auction;
        this.auction = null;
        this.stateChanged();

        return finished;
    }

    public boolean proposeTrade(Trade trade) {
        String error = trade.validate();

        if (error != null) {
            this.log("Trade not possible: " + error);
            return false;
        }

        this.log(trade.describe() + ".");
        Player receiver = trade.getReceiver();

        if (receiver.getController().respondToTrade(receiver, trade, this)) {
            trade.accept();
            this.log(receiver.getName() + " accepts the trade.");
            return true;
        }

        trade.reject();
        this.log(receiver.getName() + " rejects the trade.");

        return false;
    }

    public Player nextPlayer() {
        int count = this.players.size();

        do {
            this.currentPlayerIndex = (this.currentPlayerIndex + 1) % count;

            if (this.currentPlayerIndex == 0) {
                this.roundsPlayed++;
            }
        } while (this.players.get(this.currentPlayerIndex).isBankrupt());

        this.stateChanged();

        return this.getCurrentPlayer();
    }

    public Player getCurrentPlayer() {
        return this.players.get(this.currentPlayerIndex);
    }

    public List<Player> getActivePlayers() {
        return this.players.stream().filter(player -> !player.isBankrupt()).toList();
    }

    public Player checkWinner() {
        List<Player> active = this.getActivePlayers();

        if (active.size() == 1) {
            return active.get(0);
        }

        return null;
    }

    public void endGame(Player winner) {
        this.winner = winner;
        this.state = GameState.FINISHED;
        this.log("");
        this.log("*** " + winner.getName() + " wins the game with a net worth of $" + winner.getNetWorth() + "! ***");

        for (GameListener listener : this.listeners) {
            listener.onGameOver(winner, this);
        }
    }

    private Player richestPlayer() {
        return this.getActivePlayers().stream()
                .max(Comparator.comparingInt(Player::getNetWorth))
                .orElseThrow();
    }

    public void log(String message) {
        for (GameListener listener : this.listeners) {
            listener.onMessage(message);
        }
    }

    public void stateChanged() {
        for (GameListener listener : this.listeners) {
            listener.onStateChanged(this);
        }
    }

    public void diceRolled(Player player) {
        this.log(player.getName() + " rolls " + this.dice.getFirstDie() + " + " + this.dice.getSecondDie()
                + " = " + this.dice.getTotal() + (this.dice.isDouble() ? " (double)" : "") + ".");

        for (GameListener listener : this.listeners) {
            listener.onDiceRolled(player, this.dice);
        }
    }

    public void playerMoved(Player player, int from,
                            int to, int direction) {
        if (from == to) {
            return;
        }

        for (GameListener listener : this.listeners) {
            listener.onPlayerMoved(player, from, to, direction);
        }

        this.stateChanged();
    }

    public void addListener(GameListener listener) {
        this.listeners.add(listener);
    }

    public void setMaxRounds(int maxRounds) {
        this.maxRounds = maxRounds;
    }

    public Board getBoard() {
        return this.board;
    }

    public Dice getDice() {
        return this.dice;
    }

    public Bank getBank() {
        return this.bank;
    }

    public CardDeck getChance() {
        return this.chance;
    }

    public CardDeck getCommunityChest() {
        return this.communityChest;
    }

    public List<Player> getPlayers() {
        return List.copyOf(this.players);
    }

    public GameState getState() {
        return this.state;
    }

    public Turn getCurrentTurn() {
        return this.currentTurn;
    }

    public Auction getAuction() {
        return this.auction;
    }

    public Player getWinner() {
        return this.winner;
    }

    public int getRoundsPlayed() {
        return this.roundsPlayed;
    }
}
