package lu.uni.modelling.monopoly.board.square;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.ColorGroup;
import lu.uni.modelling.monopoly.board.upgrade.Upgrade;
import lu.uni.modelling.monopoly.board.upgrade.UpgradeType;

public class StreetProperty extends OwnableSquare {

    public static final int MAX_HOUSES = 4;
    public static final int HOTEL_LEVEL = 5;
    public static final int MONOPOLY_RENT_FACTOR = 2;

    private final int[] rents;
    private final List<Upgrade> upgrades = new ArrayList<>();
    private ColorGroup colorGroup;

    public StreetProperty(int index, String name,
                          int price, int[] rents) {
        super(index, name, price);
        this.rents = rents.clone();
    }

    @Override
    public int calculateRent(int diceTotal) {
        int level = this.getLevel();

        if (level > 0) {
            return this.rents[level];
        }

        if (this.colorGroup.isMonopolyOf(this.getOwner())) {
            return this.rents[0] * MONOPOLY_RENT_FACTOR;
        }

        return this.rents[0];
    }

    public boolean canBuild() {
        if (!this.isOwned() || this.isMortgaged() || this.hasHotel()) {
            return false;
        }

        if (!this.colorGroup.isMonopolyOf(this.getOwner()) || this.colorGroup.hasMortgagedStreet()) {
            return false;
        }

        return this.getLevel() <= this.colorGroup.getMinLevel();
    }

    public boolean canSell() {
        return this.getLevel() > 0 && this.getLevel() >= this.colorGroup.getMaxLevel();
    }

    public void addUpgrade(Upgrade upgrade) {
        this.upgrades.add(upgrade);
    }

    public Upgrade removeUpgrade() {
        if (this.upgrades.isEmpty()) {
            return null;
        }

        return this.upgrades.remove(this.upgrades.size() - 1);
    }

    public List<Upgrade> removeAllUpgrades() {
        List<Upgrade> removed = new ArrayList<>(this.upgrades);
        this.upgrades.clear();

        return removed;
    }

    public int getHouseCount() {
        return (int) this.upgrades.stream()
                .filter(upgrade -> upgrade.getType() == UpgradeType.HOUSE)
                .count();
    }

    public boolean hasHotel() {
        return this.upgrades.stream()
                .anyMatch(upgrade -> upgrade.getType() == UpgradeType.HOTEL);
    }

    public int getLevel() {
        if (this.hasHotel()) {
            return HOTEL_LEVEL;
        }

        return this.getHouseCount();
    }

    public int getRent(int level) {
        return this.rents[level];
    }

    public int getHouseCost() {
        return this.colorGroup.getHouseCost();
    }

    public ColorGroup getColorGroup() {
        return this.colorGroup;
    }

    public void setColorGroup(ColorGroup colorGroup) {
        this.colorGroup = colorGroup;
    }
}
