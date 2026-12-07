package lu.uni.modelling.monopoly.board;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.player.Player;

public class ColorGroup {

    private final ColorType color;
    private final int houseCost;
    private final List<StreetProperty> streets = new ArrayList<>();

    public ColorGroup(ColorType color, int houseCost) {
        this.color = color;
        this.houseCost = houseCost;
    }

    public void addStreet(StreetProperty street) {
        this.streets.add(street);
        street.setColorGroup(this);
    }

    public boolean isMonopolyOf(Player player) {
        if (player == null) {
            return false;
        }

        return this.streets.stream().allMatch(street -> street.getOwner() == player);
    }

    public boolean hasMortgagedStreet() {
        return this.streets.stream().anyMatch(StreetProperty::isMortgaged);
    }

    public boolean hasBuildings() {
        return this.streets.stream().anyMatch(street -> street.getLevel() > 0);
    }

    public int getMinLevel() {
        return this.streets.stream().mapToInt(StreetProperty::getLevel).min().orElse(0);
    }

    public int getMaxLevel() {
        return this.streets.stream().mapToInt(StreetProperty::getLevel).max().orElse(0);
    }

    public List<StreetProperty> getStreets() {
        return List.copyOf(this.streets);
    }

    public ColorType getColor() {
        return this.color;
    }

    public int getHouseCost() {
        return this.houseCost;
    }
}
