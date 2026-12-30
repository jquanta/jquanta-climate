package jquanta.climate.exercises.level3;

import jquanta.physics.space.SolarSystem;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static jquanta.climate.exercises.level3.AnEarthWithoutAir.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class AnEarthWithoutAirTest {

    @Test
    public void testSunlight() {
        assertEquals(1361, sunlight(SolarSystem.EARTH).si, 1);
    }

    @Test
    public void testPlanetsWithoutAir() {
        assertDegrees(-18, balance(EARTH, 0));
        assertDegrees(-47, balance(VENUS, 0));
        assertDegrees(-63, balance(MARS, 0));
    }

    @Test
    public void testBlanket() {
        assertDegrees(15.5, balance(EARTH, BLANKET));
        assertDegrees(30, balance(EARTH, 1));
    }

    @Test
    public void testTwoEarths() {
        assertDegrees(15.5, simulate(degrees(50), 1, BLANKET, null, null));
        assertDegrees(15.5, simulate(degrees(0), 1, BLANKET, null, null));
        assertDegrees(-22.7, simulate(degrees(-10), 1, BLANKET, null, null));
    }

    @Test
    public void testFreezingIsEasierThanMelting() {
        assertTrue(isFrozen(simulate(degrees(15), 0.92, BLANKET, null, null)));
        assertFalse(isFrozen(simulate(degrees(15), 0.94, BLANKET, null, null)));
        assertTrue(isFrozen(simulate(degrees(-50), 1.1, BLANKET, null, null)));
        assertFalse(isFrozen(simulate(degrees(-50), 1.15, BLANKET, null, null)));
    }

    private static boolean isFrozen(Temperature temperature) {
        return temperature.lt(degrees(-10));
    }

    private static void assertDegrees(double expected, Temperature temperature) {
        assertEquals(expected, temperature.getInUnit(Temperature.Unit.degC), 0.5);
    }

    /** Step 6: just before it freezes, it is still 11 degrees. When it melts, it jumps to 25. */
    @Test
    public void testTheJumps() {
        assertDegrees(11, simulate(degrees(15), 0.94, BLANKET, null, null));
        assertTrue(isFrozen(simulate(degrees(-50), 1.12, BLANKET, null, null)));
        assertDegrees(25, simulate(degrees(-50), 1.14, BLANKET, null, null));
        assertTrue(isFrozen(simulate(degrees(-50), 1, 0.9, null, null)));
        assertDegrees(26.6, simulate(degrees(-50), 1, 0.95, null, null));
    }

    @Test
    public void testExtraChallenges() {
        // The same as in step 2 and 4
        assertDegrees(-18, manyBlankets(EARTH, 1, 0));
        assertDegrees(30, manyBlankets(EARTH, 1, 1));
        assertTrue(manyBlankets(VENUS, 1, 110).lt(degrees(464)));
        assertTrue(manyBlankets(VENUS, 1, 111).gt(degrees(464)));
        assertDegrees(4, manyBlankets(EARTH, 0.7, 1));
        assertDegrees(-40, manyBlankets(EARTH, 0.7, 0));
        Temperature[] moon = coldestAndHottestOnTheMoon();
        assertDegrees(-177, moon[0]);
        assertDegrees(109, moon[1]);
    }
}
