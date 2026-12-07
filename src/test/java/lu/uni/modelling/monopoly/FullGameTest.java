package lu.uni.modelling.monopoly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import lu.uni.modelling.monopoly.control.BotController;
import lu.uni.modelling.monopoly.game.Bank;
import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.game.GameState;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.TokenType;

class FullGameTest {

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10})
    void botGameFinishesWithAWinner(long seed) {
        Random random = new Random(seed);
        MonopolyGame game = new MonopolyGame(new Dice(random), random);
        game.addPlayer("Ivan", TokenType.TOP_HAT, new BotController());
        game.addPlayer("Nolan", TokenType.RACE_CAR, new BotController());
        game.addPlayer("Marwane", TokenType.BATTLESHIP, new BotController());
        game.addPlayer("Jeremy", TokenType.THIMBLE, new BotController());
        game.setMaxRounds(1000);

        game.start();
        game.play();

        assertEquals(GameState.FINISHED, game.getState());
        assertNotNull(game.getWinner());
        assertTrue(game.getPlayers().stream().allMatch(player -> player.getMoney() >= 0));
        assertTrue(game.getBank().getAvailableHouses() <= Bank.HOUSES);
    }
}
