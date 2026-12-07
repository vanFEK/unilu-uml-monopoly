package lu.uni.modelling.monopoly.game;

import java.util.Random;

public class Dice {

    public static final int SIDES = 6;

    private final Random random;
    private int firstDie;
    private int secondDie;

    public Dice() {
        this(new Random());
    }

    public Dice(Random random) {
        this.random = random;
    }

    public int roll() {
        this.firstDie = this.rollDie();
        this.secondDie = this.rollDie();

        return this.getTotal();
    }

    protected int rollDie() {
        return this.random.nextInt(SIDES) + 1;
    }

    public int getTotal() {
        return this.firstDie + this.secondDie;
    }

    public boolean isDouble() {
        return this.firstDie == this.secondDie;
    }

    public int getFirstDie() {
        return this.firstDie;
    }

    public int getSecondDie() {
        return this.secondDie;
    }
}
