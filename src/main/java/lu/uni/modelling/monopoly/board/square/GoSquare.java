package lu.uni.modelling.monopoly.board.square;

import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class GoSquare extends ActionSquare {

    public static final int SALARY = 200;

    private static final String NAME = "GO";
    private static final String DESCRIPTION = "Collect $" + SALARY + " salary as you pass";

    public GoSquare(int index) {
        super(index, NAME, DESCRIPTION);
    }

    @Override
    protected void performAction(Player player, MonopolyGame game) {
        game.log(player.getName() + " is on GO.");
    }

    @Override
    public void onPass(Player player, MonopolyGame game) {
        game.getBank().pay(player, SALARY);
        game.log(player.getName() + " passes GO and collects $" + SALARY + ".");
    }

    public int getSalary() {
        return SALARY;
    }
}
