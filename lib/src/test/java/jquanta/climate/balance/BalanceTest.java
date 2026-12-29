package jquanta.climate.balance;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BalanceTest {

    private static final ClimateBox BOX = ClimateBox.AVERAGE;

    @Test
    public void testNothingHappensWithoutACause() {
        ClimateBox.State later = BOX.after(ClimateBox.START, 0, years(100));
        assertEquals(0, later.surface().si(), 1e-12);
        assertEquals(0, later.deep().si(), 1e-12);
    }

    @Test
    public void testItEndsInBalance() {
        ClimateBox.State end = BOX.after(ClimateBox.START, 2.26, years(6000));
        assertEquals(2, BOX.inTheEnd(2.26).si(), 1e-9);
        assertEquals(2, end.surface().si(), 1e-3);
        assertEquals(2, end.deep().si(), 1e-3);
    }

    @Test
    public void testTheDeepSeaIsSlower() {
        ClimateBox.State now = BOX.after(ClimateBox.START, 3.7, years(20));
        assertTrue(now.surface().si() > 3 * now.deep().si());
        assertTrue(now.deep().si() > 0);
    }

    /** What goes in either stays in the water or leaves again. */
    @Test
    public void testNoEnergyGetsLost() {
        ClimateBox closed = new ClimateBox(55, 800, 0, 0.73);
        ClimateBox.State now = closed.after(ClimateBox.START, 1, years(50));
        double water = (55 * now.surface().si() + 800 * now.deep().si()) * 1000 * 4184;
        assertEquals(1, water / years(50).si(), 1e-9);
    }

    @Test
    public void testManySmallStepsAreTheSameAsOneLargeOne() {
        ClimateBox.State now = ClimateBox.START;
        for (int year = 0; year < 30; year++) {
            now = BOX.after(now, 2, years(1));
        }
        assertEquals(BOX.after(ClimateBox.START, 2, years(30)).surface().si(), now.surface().si(), 1e-4);
    }

    @Test
    public void testYears() {
        List<ClimateYear> years = ClimateYear.fromResource("/years.csv");
        ClimateYear first = years.getFirst();
        assertEquals(1849, first.year());
        assertEquals(280, first.co2(), 1e-9);
        assertEquals(-2, first.causes().get(ClimateYear.Cause.VOLCANOES), 1e-9);
        assertEquals(-0.05, first.causes().get(ClimateYear.Cause.SMOKE), 1e-9);
        assertTrue(first.measured().isEmpty());
        assertEquals(-0.05, years.getLast().measured().orElseThrow().si(), 1e-9);
        assertTrue(ClimateYear.Cause.METHANE.human());
        assertFalse(ClimateYear.Cause.SUN.human());
    }

    private static Duration years(int number) {
        return new Duration(365.25 * number, Duration.Unit.day);
    }
}
