package lu.uni.modelling.monopoly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RentAndBuildingTest extends GameTestBase {

    @Test
    void baseRentDoublesWithAFullColourGroup() {
        this.give(this.bob, 1);
        assertEquals(2, this.street(1).calculateRent(7));

        this.give(this.bob, 3);
        assertEquals(4, this.street(1).calculateRent(7));
    }

    @Test
    void housesMustBeBuiltEvenly() {
        this.give(this.bob, 1, 3);

        assertTrue(this.bob.buildUpgrade(this.street(1)));
        assertFalse(this.bob.buildUpgrade(this.street(1)));
        assertTrue(this.bob.buildUpgrade(this.street(3)));
        assertTrue(this.bob.buildUpgrade(this.street(1)));
        assertEquals(30, this.street(1).calculateRent(7));
    }

    @Test
    void fifthBuildingBecomesAHotel() {
        this.give(this.alice, 1, 3);

        for (int i = 0; i < 4; i++) {
            this.alice.buildUpgrade(this.street(1));
            this.alice.buildUpgrade(this.street(3));
        }

        assertEquals(24, this.game.getBank().getAvailableHouses());
        assertTrue(this.alice.buildUpgrade(this.street(1)));
        assertTrue(this.street(1).hasHotel());
        assertEquals(28, this.game.getBank().getAvailableHouses());
        assertEquals(11, this.game.getBank().getAvailableHotels());
        assertEquals(250, this.street(1).calculateRent(7));
    }

    @Test
    void trainStationRentDependsOnStationsOwned() {
        this.give(this.bob, 5);
        assertEquals(25, this.property(5).calculateRent(7));

        this.give(this.bob, 15, 25, 35);
        assertEquals(200, this.property(5).calculateRent(7));
    }

    @Test
    void utilityRentDependsOnDiceTotal() {
        this.give(this.bob, 12);
        assertEquals(28, this.property(12).calculateRent(7));

        this.give(this.bob, 28);
        assertEquals(70, this.property(12).calculateRent(7));
    }

    @Test
    void landingOnOwnedPropertyPaysRent() {
        this.give(this.bob, 39);
        this.alice.place(39);

        this.game.landOn(this.alice);

        assertEquals(1450, this.alice.getMoney());
        assertEquals(1550, this.bob.getMoney());
    }

    @Test
    void mortgageIsBlockedWhileTheGroupHasBuildings() {
        this.give(this.alice, 1, 3);
        this.alice.buildUpgrade(this.street(1));

        assertFalse(this.alice.mortgage(this.street(3)));
        assertTrue(this.alice.sellUpgrade(this.street(1)));
        assertTrue(this.alice.mortgage(this.street(3)));
        assertEquals(33, this.street(3).getUnmortgageCost());
    }

    @Test
    void mortgagedPropertyCollectsNoRent() {
        this.give(this.bob, 39);
        this.bob.mortgage(this.property(39));
        this.alice.place(39);

        this.game.landOn(this.alice);

        assertEquals(1500, this.alice.getMoney());
    }
}
