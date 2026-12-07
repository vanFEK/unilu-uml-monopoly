package lu.uni.modelling.monopoly.card;

import lu.uni.modelling.monopoly.board.square.OwnableSquare;
import lu.uni.modelling.monopoly.board.square.StreetProperty;
import lu.uni.modelling.monopoly.game.MonopolyGame;
import lu.uni.modelling.monopoly.player.Player;

public class RepairCard extends Card {

    private final int costPerHouse;
    private final int costPerHotel;

    public RepairCard(String description,
                      int costPerHouse, int costPerHotel) {
        super(description);
        this.costPerHouse = costPerHouse;
        this.costPerHotel = costPerHotel;
    }

    @Override
    public void apply(Player player, MonopolyGame game) {
        int total = 0;

        for (OwnableSquare property : player.getProperties()) {
            if (property instanceof StreetProperty street) {
                total += street.getHouseCount() * this.costPerHouse;
                total += street.hasHotel() ? this.costPerHotel : 0;
            }
        }

        if (total == 0) {
            game.log(player.getName() + " has no buildings, nothing to repair.");
            return;
        }

        game.log(player.getName() + " pays $" + total + " for repairs.");
        player.payBank(total);
    }
}
