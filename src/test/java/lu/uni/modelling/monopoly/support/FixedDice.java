package lu.uni.modelling.monopoly.support;

import java.util.ArrayDeque;
import java.util.Deque;

import lu.uni.modelling.monopoly.game.Dice;

public class FixedDice extends Dice {

    private final Deque<Integer> values = new ArrayDeque<>();

    public FixedDice queue(int... dieValues) {
        for (int value : dieValues) {
            this.values.addLast(value);
        }

        return this;
    }

    @Override
    protected int rollDie() {
        if (this.values.isEmpty()) {
            return 1;
        }

        return this.values.removeFirst();
    }
}
