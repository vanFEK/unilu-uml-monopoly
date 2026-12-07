package lu.uni.modelling.monopoly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import lu.uni.modelling.monopoly.game.GameState;
import lu.uni.modelling.monopoly.game.Trade;
import lu.uni.modelling.monopoly.game.TradeStatus;

class AuctionTradeBankruptcyTest extends GameTestBase {

    @Test
    void auctionGoesToTheHighestBidder() {
        this.aliceController.bids(50, 0);
        this.bobController.bids(60);

        this.game.startAuction(this.property(1));

        assertEquals(this.bob, this.property(1).getOwner());
        assertEquals(1440, this.bob.getMoney());
    }

    @Test
    void auctionWithoutBidsLeavesThePropertyUnowned() {
        this.game.startAuction(this.property(1));

        assertNull(this.property(1).getOwner());
    }

    @Test
    void decliningToBuyStartsAnAuction() {
        this.aliceController.buys(false).bids(0);
        this.bobController.bids(30);
        this.alice.place(1);

        this.game.landOn(this.alice);

        assertEquals(this.bob, this.property(1).getOwner());
    }

    @Test
    void acceptedTradeSwapsPropertiesAndMoney() {
        this.give(this.alice, 1);
        this.give(this.bob, 3);
        Trade trade = this.alice.proposeTrade(this.bob);
        trade.addRequested(this.property(3));
        trade.setOfferedMoney(100);

        assertTrue(this.game.proposeTrade(trade));
        assertEquals(TradeStatus.ACCEPTED, trade.getStatus());
        assertEquals(this.alice, this.property(3).getOwner());
        assertEquals(1400, this.alice.getMoney());
        assertTrue(this.street(1).getColorGroup().isMonopolyOf(this.alice));
    }

    @Test
    void rejectedTradeChangesNothing() {
        this.give(this.bob, 3);
        this.bobController.acceptsTrades(false);
        Trade trade = this.alice.proposeTrade(this.bob);
        trade.addRequested(this.property(3));

        assertFalse(this.game.proposeTrade(trade));
        assertEquals(TradeStatus.REJECTED, trade.getStatus());
        assertEquals(this.bob, this.property(3).getOwner());
    }

    @Test
    void playerRaisesMoneyByMortgagingBeforeBankruptcy() {
        this.give(this.alice, 39);
        this.give(this.bob, 5);
        this.bob.deduct(this.bob.getMoney() - 10);

        assertTrue(this.bob.pay(50, this.alice));
        assertTrue(this.property(5).isMortgaged());
        assertEquals(60, this.bob.getMoney());
    }

    @Test
    void bankruptcyGivesAllAssetsToTheCreditorAndEndsTheGame() {
        this.give(this.alice, 39);
        this.give(this.bob, 1);
        this.bob.deduct(this.bob.getMoney() - 10);
        this.bob.place(39);

        this.game.landOn(this.bob);

        assertTrue(this.bob.isBankrupt());
        assertEquals(this.alice, this.property(1).getOwner());
        assertEquals(this.alice, this.game.checkWinner());

        this.game.endGame(this.game.checkWinner());

        assertEquals(GameState.FINISHED, this.game.getState());
    }
}
