package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class JailSquare extends ActionSquare {

    public static final int BAIL = 50;
    public static final int MAX_TURNS_IN_JAIL = 3;

    private static final String NAME = "Jail";
    private static final String DESCRIPTION = "In jail / just visiting";

    public JailSquare(int index) {
        super(index, NAME, DESCRIPTION);
    }

    @Override
    protected void performAction(Player player, MonopolyGame game) {
        if (!player.isInJail()) {
            game.log(player.getName() + " is just visiting the jail.");
        }
    }

    public void release(Player player, MonopolyGame game) {
        player.setInJail(false);
        game.log(player.getName() + " is out of jail.");
    }

    public int getBail() {
        return BAIL;
    }

    public int getMaxTurnsInJail() {
        return MAX_TURNS_IN_JAIL;
    }
}
