package jquanta.climate.exercises.level1;

import jquanta.climate.coast.Dike;
import jquanta.climate.coast.StormSurge;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.climate.exercises.level1.WillThisDikeHold.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WillThisDikeHoldAnswersTest {

    @Test
    public void testStep1() {
        for (StormSurge surge : StormSurge.VLISSINGEN) {
            // Exact for 1, 10, 100, 1,000 and 10,000 years, and close for the others that come at most once a year
            if (surge.onceInYears() >= 1) {
                boolean power = Math.log10(surge.onceInYears()) % 1 == 0;
                assertEquals(surge.level().si, level(surge.onceInYears()).si, power ? 1e-6 : 0.04);
            }
        }
        assertEquals(5.28, level(4000).si, 0.005);
        assertNotNull(surgeChart());
    }

    @Test
    public void testStep2And3() {
        assertEquals(8, DIKE.depth(level(100)).si, 1e-9);
        assertEquals(5.33, runUp(waves(level(100))).si, 0.005);
        row(1, 3.30, 3.45, 7.90, 4.70);
        row(10, 3.85, 3.725, 8.82, 3.78);
        row(100, 4.40, 4.00, 9.73, 2.87);
        row(1000, 4.95, 4.275, 10.65, 1.95);
        row(10_000, 5.50, 4.55, 11.57, 1.03);
        assertEquals(0.92, left(level(1)).si - left(level(10)).si, 0.005);
    }

    private static void row(double years, double sea, double waves, double highest, double left) {
        assertEquals(sea, level(years).si, 0.0051);
        assertEquals(waves, waves(level(years)).si, 0.0051);
        assertEquals(highest, highest(level(years)).si, 0.0051);
        assertEquals(left, left(level(years)).si, 0.0051);
    }

    @Test
    public void testStep4() {
        assertEquals(0.552, chanceInLife(100, 80).value(), 0.0005);
        assertEquals(0.077, chanceInLife(1000, 80).value(), 0.0005);
        assertEquals(0.008, chanceInLife(10_000, 80).value(), 0.0005);
    }

    @Test
    public void testStep5() {
        assertEquals(10, onceInYears(meters(4.40 - 0.55)), 1e-6);
        assertEquals(1.5, onceInYears(meters(4.40 - 1)), 0.05);
        assertEquals(-0.63, left(level(10_000).add(meters(1))).si, 0.005);
        assertEquals(0.62, firstDrop().si, 1e-9);
        assertEquals(1.67, left(level(1)).si - left(level(1).add(meters(1))).si, 0.005);
    }

    @Test
    public void testStep6() {
        double push = DIKE.pushOnOneMeter(level(100)).si;
        assertEquals(322_000, push, 500);
        assertEquals(33, push / 9.81 / 1000, 0.5);
        assertEquals(2398, DIKE.massOfOneMeter().getInUnit(Mass.Unit.t), 0.5);
        assertEquals(37, DIKE.neededToSlide().si / push, 0.5);
    }

    /** The night of 1 February 1953: 4.55 meters. */
    @Test
    public void test1953() {
        assertEquals(187, onceInYears(meters(4.55)), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        Dike steep = new Dike(DIKE.crest(), DIKE.foot(), DIKE.crestWidth(), 1.0 / 3, DIKE.innerSlope());
        double runUp = waves(level(100)).si * 8 * steep.outerSlope();
        assertEquals(10.67, runUp, 0.005);
        assertEquals(15.07, level(100).si + runUp, 0.005);
        assertEquals(13.23, highest(level(10_000).add(meters(1))).si, 0.005);
        assertEquals(0.113, chanceInLife(250, 30).value(), 0.0005);
    }
}
