package lu.uni.modelling.monopoly.game;

import java.util.ArrayList;
import java.util.List;

import lu.uni.modelling.monopoly.board.upgrade.Upgrade;
import lu.uni.modelling.monopoly.board.upgrade.UpgradeType;
import lu.uni.modelling.monopoly.player.Player;

public class Bank {

    public static final int HOUSES = 32;
    public static final int HOTELS = 12;

    private final List<Upgrade> houses = new ArrayList<>();
    private final List<Upgrade> hotels = new ArrayList<>();

    public Bank() {
        for (int i = 0; i < HOUSES; i++) {
            this.houses.add(new Upgrade(UpgradeType.HOUSE));
        }

        for (int i = 0; i < HOTELS; i++) {
            this.hotels.add(new Upgrade(UpgradeType.HOTEL));
        }
    }

    public void pay(Player player, int amount) {
        player.receive(amount);
    }

    public void collect(Player player, int amount) {
        player.deduct(amount);
    }

    public Upgrade takeUpgrade(UpgradeType type) {
        List<Upgrade> stock = this.stockOf(type);

        if (stock.isEmpty()) {
            return null;
        }

        return stock.remove(stock.size() - 1);
    }

    public void returnUpgrade(Upgrade upgrade) {
        this.stockOf(upgrade.getType()).add(upgrade);
    }

    public int getAvailableHouses() {
        return this.houses.size();
    }

    public int getAvailableHotels() {
        return this.hotels.size();
    }

    private List<Upgrade> stockOf(UpgradeType type) {
        if (type == UpgradeType.HOUSE) {
            return this.houses;
        }

        return this.hotels;
    }
}
