package lu.uni.modelling.monopoly.board.square;

public class Utility extends OwnableSquare {

    public static final int PRICE = 150;

    private static final int RENT_FACTOR_ONE_OWNED = 4;
    private static final int RENT_FACTOR_BOTH_OWNED = 10;
    private static final int UTILITY_COUNT = 2;

    public Utility(int index, String name) {
        super(index, name, PRICE);
    }

    @Override
    public int calculateRent(int diceTotal) {
        long owned = this.getOwner().getProperties().stream()
                .filter(property -> property instanceof Utility)
                .count();

        if (owned == UTILITY_COUNT) {
            return diceTotal * RENT_FACTOR_BOTH_OWNED;
        }

        return diceTotal * RENT_FACTOR_ONE_OWNED;
    }
}
