package lu.uni.modelling.monopoly.player;

public enum TokenType {
    TOP_HAT("Top hat"),
    RACE_CAR("Race car"),
    BATTLESHIP("Battleship"),
    THIMBLE("Thimble"),
    BOOT("Boot"),
    SCOTTIE_DOG("Scottie dog"),
    WHEELBARROW("Wheelbarrow"),
    IRON("Iron");

    private final String label;

    TokenType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
