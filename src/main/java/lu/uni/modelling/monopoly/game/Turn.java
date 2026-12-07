package lu.uni.modelling.monopoly.game;

import lu.uni.modelling.monopoly.player.Player;

public class Turn {

    public static final int MAX_DOUBLES = 3;

    private final Player player;
    private final MonopolyGame game;
    private int doublesCount;
    private boolean hasRolled;

    public Turn(Player player, MonopolyGame game) {
        this.player = player;
        this.game = game;
    }

    public int rollAndMove() {
        Dice dice = this.game.getDice();
        int total = this.player.rollDice(dice);
        this.hasRolled = true;

        if (dice.isDouble()) {
            this.doublesCount++;
        }

        if (this.doublesCount == MAX_DOUBLES) {
            this.game.log(this.player.getName() + " rolled a third double in a row.");
            this.player.goToJail();

            return total;
        }

        int newIndex = this.game.getBoard().getNextIndex(this.player.getPosition(), total);
        this.player.moveTo(newIndex, true);

        return total;
    }

    public boolean canRollAgain() {
        return this.hasRolled
                && this.game.getDice().isDouble()
                && this.doublesCount < MAX_DOUBLES
                && !this.player.isInJail()
                && !this.player.isBankrupt();
    }

    public void end() {
        this.game.log(this.player.getName() + " ends the turn.");
    }

    public Player getPlayer() {
        return this.player;
    }

    public int getDoublesCount() {
        return this.doublesCount;
    }

    public boolean hasRolled() {
        return this.hasRolled;
    }
}
