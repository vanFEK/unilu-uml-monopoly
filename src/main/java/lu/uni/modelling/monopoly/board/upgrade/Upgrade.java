package lu.uni.modelling.monopoly.board.upgrade;

public class Upgrade {

    private final UpgradeType type;

    public Upgrade(UpgradeType type) {
        this.type = type;
    }

    public UpgradeType getType() {
        return this.type;
    }
}
