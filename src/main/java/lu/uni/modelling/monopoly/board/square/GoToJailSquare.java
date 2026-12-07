package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class GoToJailSquare extends ActionSquare {

    public GoToJailSquare(int index) {
        super(index, "Go To Jail", "Go directly to jail");
    }

    @Override
    protected void performAction(Player player, MonopolyGame game) {
        game.log(player.getName() + " landed on Go To Jail.");
        player.goToJail();
    }
}
