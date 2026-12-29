package jquanta.climate.exercises.level1;

import jquanta.common.Probability;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static jquanta.climate.exercises.level1.WillThisDikeHold.meters;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in WillThisDikeHold. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WillThisDikeHoldTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testLevel() {
        check(3.30, WillThisDikeHold.level(1), "level");
        check(4.40, WillThisDikeHold.level(100), "level");
        check(3.30 + 0.55 / 2, WillThisDikeHold.level(Math.sqrt(10)), "level");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testWaves() {
        // The foot of the dike is at -3.60 meters
        check(3, WillThisDikeHold.waves(meters(2.40)), "waves");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testRunUp() {
        check(4, WillThisDikeHold.runUp(meters(3)), "runUp");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testHighest() {
        // 2.40 meters of sea, waves of 3 meters, and they run up 4 meters
        check(6.40, WillThisDikeHold.highest(meters(2.40)), "highest");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testLeft() {
        check(6.20, WillThisDikeHold.left(meters(2.40)), "left");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testChanceInLife() {
        Probability chance = WillThisDikeHold.chanceInLife(2, 3);

        assertNotNull(chance, "chanceInLife still returns null");
        // Three times nothing: 1/2 × 1/2 × 1/2 = 1/8
        assertEquals(0.875, chance.value(), 1e-9);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testOnceInYears() {
        assertEquals(1, WillThisDikeHold.onceInYears(meters(3.30)), 1e-6);
        assertEquals(10, WillThisDikeHold.onceInYears(meters(3.85)), 1e-6);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testFirstDrop() {
        check(0.62, WillThisDikeHold.firstDrop(), "firstDrop");
    }

    private static void check(double expected, Length length, String method) {
        assertNotNull(length, method + " still returns null");
        assertEquals(expected, length.si, 1e-6);
    }
}
