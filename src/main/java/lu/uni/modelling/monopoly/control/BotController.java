package lu.uni.modelling.monopoly.control;

import java.util.List;

import lu.uni.modelling.monopoly.board.ColorGroup;
import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.player.Player;

public class BotController implements PlayerController {

    private static final int RESERVE = 150;
    private static final int BID_STEP = 10;
    private static final int MAX_BUILDS_PER_TURN = 3;
    private static final int BAIL_MONEY_THRESHOLD = 400;
    private static final int UNMORTGAGE_RESERVE_FACTOR = 3;
    private static final int BUILD_RESERVE_FACTOR = 2;
    private static final int OPENING_BID_DIVISOR = 2;
    private static final int TRADE_GAIN_PERCENT = 120;
    private static final int TRADE_OFFER_PERCENT = 150;

    private final long thinkingMillis;

    public BotController() {
        this(0);
    }

    public BotController(long thinkingMillis) {
        this.thinkingMillis = thinkingMillis;
    }

    @Override
    public void waitForRoll(Player player, MonopolyGame game) {
        this.pause();
    }

    @Override
    public boolean wantsToBuy(Player player, OwnableSquare property, MonopolyGame game) {
        this.pause();

        return player.getMoney() - property.getPrice() >= RESERVE;
    }

    @Override
    public int askBid(Player bidder, OwnableSquare property,
                      int highestBid, MonopolyGame game) {
        int limit = Math.min(property.getPrice(), bidder.getMoney() - RESERVE);
        int next = Math.max(highestBid + BID_STEP, property.getPrice() / OPENING_BID_DIVISOR);

        if (next > limit) {
            return 0;
        }

        return next;
    }

    @Override
    public JailChoice chooseJailAction(Player player, MonopolyGame game) {
        this.pause();

        if (!player.getJailCards().isEmpty()) {
            return JailChoice.USE_CARD;
        }

        if (player.getMoney() >= BAIL_MONEY_THRESHOLD) {
            return JailChoice.PAY_BAIL;
        }

        return JailChoice.ROLL_FOR_DOUBLE;
    }

    @Override
    public void manageTurn(Player player, MonopolyGame game) {
        this.tryToCompleteGroup(player, game);

        for (OwnableSquare property : player.getProperties()) {
            if (property.isMortgaged() && player.getMoney() - property.getUnmortgageCost() >= RESERVE * UNMORTGAGE_RESERVE_FACTOR) {
                player.unmortgage(property);
            }
        }

        int builds = 0;
        boolean built = true;

        while (built && builds < MAX_BUILDS_PER_TURN) {
            built = false;

            for (OwnableSquare property : player.getProperties()) {
                if (builds >= MAX_BUILDS_PER_TURN) {
                    break;
                }

                if (property instanceof StreetProperty street && street.canBuild()
                        && player.getMoney() - street.getHouseCost() >= RESERVE * BUILD_RESERVE_FACTOR
                        && player.buildUpgrade(street)) {
                    builds++;
                    built = true;
                }
            }
        }
    }

    @Override
    public boolean respondToTrade(Player receiver, Trade trade, MonopolyGame game) {
        this.pause();
        int received = trade.getOfferedMoney();
        int given = trade.getRequestedMoney();

        for (OwnableSquare property : trade.getOfferedProperties()) {
            received += property.getPrice();
        }

        for (OwnableSquare property : trade.getRequestedProperties()) {
            given += property.getPrice();
        }

        return received >= given * TRADE_GAIN_PERCENT / 100 && receiver.getMoney() - trade.getRequestedMoney() >= RESERVE;
    }

    private void tryToCompleteGroup(Player player, MonopolyGame game) {
        for (ColorGroup group : game.getBoard().getColorGroups()) {
            List<StreetProperty> missing = group.getStreets().stream()
                    .filter(street -> street.getOwner() != player)
                    .toList();

            if (missing.size() != 1 || missing.get(0).getOwner() == null) {
                continue;
            }

            StreetProperty wanted = missing.get(0);
            int offer = wanted.getPrice() * TRADE_OFFER_PERCENT / 100;

            if (wanted.isMortgaged() || group.hasBuildings() || player.getMoney() - offer < RESERVE) {
                continue;
            }

            Trade trade = player.proposeTrade(wanted.getOwner());
            trade.addRequested(wanted);
            trade.setOfferedMoney(offer);
            game.proposeTrade(trade);

            return;
        }
    }

    private void pause() {
        if (this.thinkingMillis <= 0) {
            return;
        }

        try {
            Thread.sleep(this.thinkingMillis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
