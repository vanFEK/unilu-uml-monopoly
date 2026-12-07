package lu.uni.modelling.monopoly;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;
import lu.uni.modelling.monopoly.player.TokenType;
import lu.uni.modelling.monopoly.support.FixedDice;
import lu.uni.modelling.monopoly.support.ScriptedController;

abstract class GameTestBase {

    protected FixedDice dice;
    protected MonopolyGame game;
    protected ScriptedController aliceController;
    protected ScriptedController bobController;
    protected Player alice;
    protected Player bob;

    @BeforeEach
    void setUpGame() {
        this.dice = new FixedDice();
        this.game = new MonopolyGame(this.dice, new Random(1));
        this.aliceController = new ScriptedController();
        this.bobController = new ScriptedController();
        this.alice = this.game.addPlayer("Alice", TokenType.BOOT, this.aliceController);
        this.bob = this.game.addPlayer("Bob", TokenType.IRON, this.bobController);
        this.dice.queue(6, 6, 1, 1);
        this.game.start();
    }

    protected OwnableSquare property(int index) {
        return (OwnableSquare) this.game.getBoard().getSquare(index);
    }

    protected StreetProperty street(int index) {
        return (StreetProperty) this.game.getBoard().getSquare(index);
    }

    protected void give(Player player, int... indexes) {
        for (int index : indexes) {
            player.receive(this.property(index).getPrice());
            player.buyProperty(this.property(index));
        }
    }
}
