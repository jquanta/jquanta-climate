package jquanta.climate.exercises.level3;

import jquanta.climate.balance.ClimateBox;
import jquanta.climate.balance.ClimateYear;
import jquanta.climate.balance.ClimateYear.Cause;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static jquanta.climate.exercises.level3.WhyWarmer.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhyWarmerAnswersTest {

    private static final double NOW = extra(YEARS.getLast(), PEOPLE);

    @Test
    public void testStep1() {
        assertEquals(240, TAKES_IN, 0.5);
        assertEquals(-18, celsius(balance(TAKES_IN)), 0.5);
        double ground = radiates(new Temperature(15, Temperature.Unit.degC));
        assertEquals(391, ground, 0.5);
        assertEquals(151, ground - TAKES_IN, 0.7);
        assertEquals(100, 1361.0 / 4 - TAKES_IN, 0.5);
    }

    @Test
    public void testStep2() {
        assertEquals(278, YEARS.getFirst().co2(), 0.5);
        assertEquals(425.6, YEARS.getLast().co2(), 0.05);
        double[][] rows = {{425.6, 2.27, 2.0}, {556.8, 3.71, 3.3}, {1113.6, 7.42, 6.6}};
        for (double[] row : rows) {
            assertEquals(row[1], co2(row[0]), 0.005);
            assertEquals(row[2], ClimateBox.AVERAGE.inTheEnd(co2(row[0])).si, 0.05);
        }
    }

    @Test
    public void testStep3() {
        ClimateYear last = YEARS.getLast();
        assertEquals(2025, last.year());
        assertEquals(3.10, NOW, 0.005);
        assertEquals(0.26, extra(last, NATURE), 0.005);
        assertEquals(2.37, last.causes().get(Cause.CO2), 0.005);
        assertEquals(-0.96, last.causes().get(Cause.SMOKE), 0.005);
        assertEquals(2.37, Collections.max(last.causes().values()), 0.005);
        assertEquals(-0.96, Collections.min(last.causes().values()), 0.005);
    }

    @Test
    public void testStep4And5() {
        assertEquals(1.26, average(measured(), 2016, 2025), 0.005);
        check(1.57, ALL);
        check(0.16, NATURE);
        check(0.01, EnumSet.of(Cause.SUN));
        check(0.15, EnumSet.of(Cause.VOLCANOES));
        check(1.41, PEOPLE);
        check(1.13, EnumSet.of(Cause.CO2));
        check(2.21, EnumSet.complementOf(EnumSet.of(Cause.SMOKE)));
        assertNotNull(chart());
    }

    private static void check(double degrees, Set<Cause> causes) {
        assertEquals(degrees, average(warming(causes), 2016, 2025), 0.0051);
    }

    @Test
    public void testVolcanoes() {
        List<Double> all = warming(ALL);
        double[][] rows = {{1883, 0.09, 0.02}, {1885, -0.29, -0.11}, {1991, 0.62, 0.67}, {1992, 0.45, 0.47}};
        for (double[] row : rows) {
            assertEquals(row[1], all.get((int) row[0] - 1750), 0.0051);
            assertEquals(row[2], measured().get((int) row[0] - 1750), 0.0051);
        }
        // Tambora
        assertEquals(-1.5, all.get(1817 - 1750), 0.05);
        assertEquals(Collections.min(all.subList(1800 - 1750, 1900 - 1750)), all.get(1817 - 1750));
    }

    @Test
    public void testStep6() {
        future(2, 1.62, 1.35);
        future(NOW, 1.79, 1.96);
        future(6, 2.25, 3.56);
        List<Double> goesOn = WhyWarmer.future(NOW, 6);
        assertTrue(goesOn.get(2040 - 1750) <= 2 && goesOn.get(2041 - 1750) > 2);
    }

    private static void future(double watts, double in2050, double in2100) {
        List<Double> degrees = WhyWarmer.future(NOW, watts);
        assertEquals(in2050, degrees.get(2050 - 1750), 0.0051);
        assertEquals(in2100, degrees.get(2100 - 1750), 0.0051);
    }

    @Test
    public void testExtraChallenges() {
        double clean = NOW - YEARS.getLast().causes().get(Cause.SMOKE);
        assertEquals(2.33, WhyWarmer.future(clean, clean).get(2050 - 1750), 0.0051);
        assertEquals(1.58, people(0.93), 0.005);
        assertEquals(1.20, people(1.48), 0.005);
    }

    /** What people cause, on an Earth that loses this many watts more for every degree. */
    private static double people(double lossPerDegree) {
        ClimateBox box = new ClimateBox(55, 800, lossPerDegree, 0.73);
        ClimateBox.State now = ClimateBox.START;
        List<Double> degrees = new ArrayList<>();
        for (ClimateYear year : YEARS) {
            now = box.after(now, extra(year, PEOPLE), ONE_YEAR);
            degrees.add(now.surface().si);
        }
        return average(degrees, 2016, 2025) - average(degrees, 1850, 1900);
    }
}
