package lu.uni.modelling.monopoly.control;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.player.Player;

public interface PlayerController {

    void waitForRoll(Player player, MonopolyGame game);

    boolean wantsToBuy(Player player, OwnableSquare property, MonopolyGame game);

    int askBid(Player bidder, OwnableSquare property,
               int highestBid, MonopolyGame game);

    JailChoice chooseJailAction(Player player, MonopolyGame game);

    void manageTurn(Player player, MonopolyGame game);

    boolean respondToTrade(Player receiver, Trade trade, MonopolyGame game);
}
