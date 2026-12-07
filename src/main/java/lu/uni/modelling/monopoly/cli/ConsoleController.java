package lu.uni.modelling.monopoly.cli;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.square.JailSquare;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.control.JailChoice;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.player.Player;

public class ConsoleController implements PlayerController {

    private static final String ROLL_PROMPT = "%s, press Enter to roll the dice...";
    private static final String BUY_QUESTION = "Buy %s for $%d? You have $%d";
    private static final String BID_QUESTION = "%s, your bid for %s (highest $%d, you have $%d, 0 = withdraw): ";
    private static final String PAY_BAIL_OPTION = "Pay $" + JailSquare.BAIL + " bail";
    private static final String ROLL_FOR_DOUBLE_OPTION = "Roll for a double";
    private static final String USE_CARD_OPTION = "Use a Get Out of Jail Free card";
    private static final String JAIL_QUESTION = "%s is in jail. What do you want to do?";
    private static final String CONTINUE = "Continue";
    private static final String SHOW_PLAYERS = "Show players";
    private static final String SHOW_PROPERTIES = "Show my properties";
    private static final String BUILD = "Build a house/hotel";
    private static final String SELL = "Sell a house/hotel";
    private static final String MORTGAGE = "Mortgage a property";
    private static final String UNMORTGAGE = "Unmortgage a property";
    private static final String TRADE = "Propose a trade";
    private static final List<String> TURN_ACTIONS = List.of(CONTINUE, SHOW_PLAYERS, SHOW_PROPERTIES,
            BUILD, SELL, MORTGAGE, UNMORTGAGE, TRADE);
    private static final String NEXT_QUESTION = "%s ($%d), what next?";
    private static final String TRADE_QUESTION = "%s, do you accept: %s?";
    private static final String INDENT = "  ";
    private static final String NO_PROPERTIES = INDENT + "You do not own any property yet.";
    private static final String JAIL_CARDS = INDENT + "Get Out of Jail Free cards: %d";
    private static final String CANNOT_BUILD = INDENT + "You cannot build anywhere (you need a full colour group without mortgages).";
    private static final String BUILD_QUESTION = "Build on which street?";
    private static final String BUILD_FAILED = INDENT + "Building is not possible (money or bank stock).";
    private static final String SELL_QUESTION = "Sell a building on which street?";
    private static final String SELL_FAILED = INDENT + "Selling is not possible right now.";
    private static final String MORTGAGE_QUESTION = "Mortgage which property?";
    private static final String MORTGAGE_FAILED = INDENT + "Sell the buildings of this colour group first.";
    private static final String UNMORTGAGE_QUESTION = "Unmortgage which property?";
    private static final String UNMORTGAGE_FAILED = INDENT + "You need $%d.";
    private static final String TRADE_PARTNER_QUESTION = "Trade with whom?";
    private static final String OFFER_PROPERTY = "Add a property you offer";
    private static final String WANT_PROPERTY = "Add a property you want";
    private static final String OFFER_MONEY = "Money you offer: ";
    private static final String WANT_MONEY = "Money you want: ";
    private static final String PICK_SUFFIX = " (0 when done):";

    private final ConsoleIO io;

    public ConsoleController(ConsoleIO io) {
        this.io = io;
    }

    @Override
    public void waitForRoll(Player player, MonopolyGame game) {
        this.io.ask(String.format(ROLL_PROMPT, player.getName()));
    }

    @Override
    public boolean wantsToBuy(Player player, OwnableSquare property, MonopolyGame game) {
        return this.io.askYesNo(String.format(BUY_QUESTION, property.getName(), property.getPrice(), player.getMoney()));
    }

    @Override
    public int askBid(Player bidder, OwnableSquare property,
                      int highestBid, MonopolyGame game) {
        String question = String.format(BID_QUESTION, bidder.getName(), property.getName(), highestBid, bidder.getMoney());

        return this.io.askInt(question, 0, Integer.MAX_VALUE);
    }

    @Override
    public JailChoice chooseJailAction(Player player, MonopolyGame game) {
        List<String> options = new ArrayList<>(List.of(PAY_BAIL_OPTION, ROLL_FOR_DOUBLE_OPTION));

        if (!player.getJailCards().isEmpty()) {
            options.add(USE_CARD_OPTION);
        }

        while (true) {
            String choice = this.io.choose(String.format(JAIL_QUESTION, player.getName()), options);

            if (choice == null) {
                continue;
            }

            if (choice.equals(PAY_BAIL_OPTION)) {
                return JailChoice.PAY_BAIL;
            }

            if (choice.equals(USE_CARD_OPTION)) {
                return JailChoice.USE_CARD;
            }

            return JailChoice.ROLL_FOR_DOUBLE;
        }
    }

    @Override
    public void manageTurn(Player player, MonopolyGame game) {
        while (true) {
            String action = this.io.choose(String.format(NEXT_QUESTION, player.getName(), player.getMoney()), TURN_ACTIONS);

            if (action == null || action.equals(CONTINUE)) {
                return;
            }

            switch (action) {
                case SHOW_PLAYERS -> game.getPlayers().forEach(other -> this.io.println(INDENT + ConsoleView.describe(other)));
                case SHOW_PROPERTIES -> this.showProperties(player);
                case BUILD -> this.build(player);
                case SELL -> this.sell(player);
                case MORTGAGE -> this.mortgage(player);
                case UNMORTGAGE -> this.unmortgage(player);
                case TRADE -> this.trade(player, game);
                default -> {
                }
            }
        }
    }

    @Override
    public boolean respondToTrade(Player receiver, Trade trade, MonopolyGame game) {
        return this.io.askYesNo(String.format(TRADE_QUESTION, receiver.getName(), trade.describe()));
    }

    private void showProperties(Player player) {
        if (player.getProperties().isEmpty()) {
            this.io.println(NO_PROPERTIES);
        }

        player.getProperties().forEach(property -> this.io.println(INDENT + ConsoleView.describe(property)));
        this.io.println(String.format(JAIL_CARDS, player.getJailCards().size()));
    }

    private void build(Player player) {
        List<StreetProperty> streets = this.streets(player).stream().filter(StreetProperty::canBuild).toList();

        if (streets.isEmpty()) {
            this.io.println(CANNOT_BUILD);
            return;
        }

        StreetProperty street = this.io.choose(BUILD_QUESTION, streets);

        if (street != null && !player.buildUpgrade(street)) {
            this.io.println(BUILD_FAILED);
        }
    }

    private void sell(Player player) {
        List<StreetProperty> streets = this.streets(player).stream().filter(StreetProperty::canSell).toList();
        StreetProperty street = this.io.choose(SELL_QUESTION, streets);

        if (street != null && !player.sellUpgrade(street)) {
            this.io.println(SELL_FAILED);
        }
    }

    private void mortgage(Player player) {
        List<OwnableSquare> candidates = player.getProperties().stream().filter(property -> !property.isMortgaged()).toList();
        OwnableSquare property = this.io.choose(MORTGAGE_QUESTION, candidates);

        if (property != null && !player.mortgage(property)) {
            this.io.println(MORTGAGE_FAILED);
        }
    }

    private void unmortgage(Player player) {
        List<OwnableSquare> candidates = player.getProperties().stream().filter(OwnableSquare::isMortgaged).toList();
        OwnableSquare property = this.io.choose(UNMORTGAGE_QUESTION, candidates);

        if (property != null && !player.unmortgage(property)) {
            this.io.println(String.format(UNMORTGAGE_FAILED, property.getUnmortgageCost()));
        }
    }

    private void trade(Player player, MonopolyGame game) {
        List<Player> others = game.getActivePlayers().stream().filter(other -> other != player).toList();
        Player receiver = this.io.choose(TRADE_PARTNER_QUESTION, others);

        if (receiver == null) {
            return;
        }

        Trade trade = player.proposeTrade(receiver);
        this.pickProperties(OFFER_PROPERTY, player.getProperties(), trade, true);
        this.pickProperties(WANT_PROPERTY, receiver.getProperties(), trade, false);
        trade.setOfferedMoney(this.io.askInt(OFFER_MONEY, 0, player.getMoney()));
        trade.setRequestedMoney(this.io.askInt(WANT_MONEY, 0, receiver.getMoney()));
        game.proposeTrade(trade);
    }

    private void pickProperties(String title, List<OwnableSquare> source,
                                Trade trade, boolean offered) {
        List<OwnableSquare> remaining = new ArrayList<>(source);

        while (!remaining.isEmpty()) {
            OwnableSquare property = this.io.choose(title + PICK_SUFFIX, remaining);

            if (property == null) {
                return;
            }

            remaining.remove(property);

            if (offered) {
                trade.addOffered(property);
            } else {
                trade.addRequested(property);
            }
        }
    }

    private List<StreetProperty> streets(Player player) {
        return player.getProperties().stream()
                .filter(property -> property instanceof StreetProperty)
                .map(property -> (StreetProperty) property)
                .toList();
    }
}
