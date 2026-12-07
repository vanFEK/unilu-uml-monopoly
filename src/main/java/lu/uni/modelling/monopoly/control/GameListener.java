package lu.uni.modelling.monopoly.control;

import lu.uni.modelling.monopoly.game.Dice;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public interface GameListener {

    void onMessage(String message);

    default void onDiceRolled(Player player, Dice dice) {
    }

    default void onStateChanged(MonopolyGame game) {
    }

    default void onPlayerMoved(Player player, int from,
                               int to, int direction) {
    }

    default void onGameOver(Player winner, MonopolyGame game) {
    }
}
