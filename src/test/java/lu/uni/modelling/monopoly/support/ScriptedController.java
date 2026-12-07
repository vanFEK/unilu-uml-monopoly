package lu.uni.modelling.monopoly.support;

import java.util.ArrayDeque;
import java.util.Deque;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.control.JailChoice;
import lu.uni.modelling.monopoly.control.PlayerController;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.player.Player;

public class ScriptedController implements PlayerController {

    private final Deque<Integer> bids = new ArrayDeque<>();
    private boolean buys = true;
    private boolean acceptsTrades = true;
    private JailChoice jailChoice = JailChoice.ROLL_FOR_DOUBLE;

    public ScriptedController buys(boolean buys) {
        this.buys = buys;
        return this;
    }

    public ScriptedController bids(int... amounts) {
        for (int amount : amounts) {
            this.bids.addLast(amount);
        }

        return this;
    }

    public ScriptedController acceptsTrades(boolean acceptsTrades) {
        this.acceptsTrades = acceptsTrades;
        return this;
    }

    public ScriptedController jailChoice(JailChoice jailChoice) {
        this.jailChoice = jailChoice;
        return this;
    }

    @Override
    public void waitForRoll(Player player, MonopolyGame game) {
    }

    @Override
    public boolean wantsToBuy(Player player, OwnableSquare property, MonopolyGame game) {
        return this.buys;
    }

    @Override
    public int askBid(Player bidder, OwnableSquare property,
                      int highestBid, MonopolyGame game) {
        if (this.bids.isEmpty()) {
            return 0;
        }

        return this.bids.removeFirst();
    }

    @Override
    public JailChoice chooseJailAction(Player player, MonopolyGame game) {
        return this.jailChoice;
    }

    @Override
    public void manageTurn(Player player, MonopolyGame game) {
    }

    @Override
    public boolean respondToTrade(Player receiver, Trade trade, MonopolyGame game) {
        return this.acceptsTrades;
    }
}
