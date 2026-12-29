package jquanta.climate.exercises.level3;

import jquanta.climate.balance.ClimateBox;
import jquanta.climate.balance.ClimateYear.Cause;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import static jquanta.climate.exercises.level3.WhyWarmer.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhyWarmer. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhyWarmerTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testRadiates() {
        assertEquals(315.7, WhyWarmer.radiates(new Temperature(0, Temperature.Unit.degC)), 0.1, "Did you use kelvin?");
        assertEquals(1099.7, WhyWarmer.radiates(new Temperature(100, Temperature.Unit.degC)), 0.5);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testBalance() {
        Temperature temperature = WhyWarmer.balance(315.7);

        assertNotNull(temperature, "balance still returns null");
        assertEquals(0, celsius(temperature), 0.1);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testCo2() {
        assertEquals(0, WhyWarmer.co2(YEARS.getFirst().co2()), 1e-9);
        assertEquals(3.708, WhyWarmer.co2(2 * YEARS.getFirst().co2()), 1e-3);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testExtra() {
        assertEquals(2.371, WhyWarmer.extra(YEARS.getLast(), EnumSet.of(Cause.CO2)), 1e-9);
        assertEquals(2.371 - 0.962, WhyWarmer.extra(YEARS.getLast(), EnumSet.of(Cause.CO2, Cause.SMOKE)), 1e-9);
        assertEquals(0, WhyWarmer.extra(YEARS.getLast(), EnumSet.noneOf(Cause.class)), 1e-9);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSimulate() {
        // Always 2 watts, for 200 years
        List<Double> degrees = WhyWarmer.simulate(Collections.nCopies(200, 2.0));

        assertNotNull(degrees, "simulate still returns null");
        assertEquals(200, degrees.size());
        assertEquals(0, average(degrees, 1850, 1900), 1e-9, "The average of 1850 to 1900 must be zero");
        double first = ClimateBox.AVERAGE.after(ClimateBox.START, 2, ONE_YEAR).surface().si;
        double second = ClimateBox.AVERAGE.after(ClimateBox.AVERAGE.after(ClimateBox.START, 2, ONE_YEAR), 2, ONE_YEAR).surface().si;
        assertEquals(second - first, degrees.get(1) - degrees.get(0), 1e-9, "Does your Earth remember the year before?");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testWarming() {
        List<Double> nothing = WhyWarmer.warming(EnumSet.noneOf(Cause.class));

        assertNotNull(nothing, "warming still returns null");
        assertEquals(YEARS.size(), nothing.size());
        assertTrue(nothing.stream().allMatch(degrees -> Math.abs(degrees) < 1e-9), "Without causes, nothing happens");
        assertTrue(WhyWarmer.warming(EnumSet.of(Cause.CO2)).getLast() > 1);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testFuture() {
        List<Double> same = WhyWarmer.future(3, 3);
        List<Double> more = WhyWarmer.future(3, 6);

        assertNotNull(same, "future still returns null");
        assertEquals(2100 - 1750 + 1, same.size());
        assertEquals(same.get(2025 - 1750), more.get(2025 - 1750), 1e-9);
        assertTrue(more.getLast() > same.getLast() + 1);
    }
}
