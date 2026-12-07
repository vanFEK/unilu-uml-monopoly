package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class FreeParkingSquare extends ActionSquare {

    public FreeParkingSquare(int index) {
        super(index, "Free Parking", "Nothing happens");
    }

    @Override
    protected void performAction(Player player, MonopolyGame game) {
        game.log(player.getName() + " rests on Free Parking.");
    }
}
