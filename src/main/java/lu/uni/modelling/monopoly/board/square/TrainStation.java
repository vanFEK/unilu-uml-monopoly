package lu.uni.modelling.monopoly.board.square;

public class TrainStation extends OwnableSquare {

    public static final int PRICE = 200;
    public static final int BASE_RENT = 25;

    public TrainStation(int index, String name) {
        super(index, name, PRICE);
    }

    @Override
    public int calculateRent(int diceTotal) {
        long owned = this.getOwner().getProperties().stream()
                .filter(property -> property instanceof TrainStation)
                .count();

        return BASE_RENT * (1 << (owned - 1));
    }
}
