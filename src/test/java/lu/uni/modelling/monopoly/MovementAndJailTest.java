package lu.uni.modelling.monopoly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import lu.uni.modelling.monopoly.control.JailChoice;

class MovementAndJailTest extends GameTestBase {

    @Test
    void passingGoPaysTheSalary() {
        this.alice.place(38);
        this.dice.queue(2, 3);

        this.game.playTurn();

        assertEquals(3, this.alice.getPosition());
        assertEquals(this.alice, this.property(3).getOwner());
        assertEquals(1500 + 200 - 60, this.alice.getMoney());
    }

    @Test
    void thirdDoubleSendsThePlayerToJail() {
        this.dice.queue(2, 2, 3, 3, 4, 4);

        this.game.playTurn();

        assertTrue(this.alice.isInJail());
        assertEquals(10, this.alice.getPosition());
        assertEquals(this.bob, this.game.getCurrentPlayer());
    }

    @Test
    void doubleInJailReleasesWithoutExtraRoll() {
        this.alice.goToJail();
        this.aliceController.jailChoice(JailChoice.ROLL_FOR_DOUBLE);
        this.dice.queue(2, 2);

        this.game.playTurn();

        assertFalse(this.alice.isInJail());
        assertEquals(14, this.alice.getPosition());
        assertEquals(this.bob, this.game.getCurrentPlayer());
    }

    @Test
    void thirdFailedAttemptForcesTheBail() {
        this.alice.goToJail();
        this.alice.addJailTurn();
        this.alice.addJailTurn();
        this.dice.queue(1, 2);

        this.game.playTurn();

        assertFalse(this.alice.isInJail());
        assertEquals(13, this.alice.getPosition());
        assertEquals(1500 - 50 - 140, this.alice.getMoney());
    }

    @Test
    void payingBailLetsThePlayerRollNormally() {
        this.alice.goToJail();
        this.aliceController.jailChoice(JailChoice.PAY_BAIL).buys(false);
        this.dice.queue(3, 5);

        this.game.playTurn();

        assertFalse(this.alice.isInJail());
        assertEquals(18, this.alice.getPosition());
        assertEquals(1450, this.alice.getMoney());
    }
}
