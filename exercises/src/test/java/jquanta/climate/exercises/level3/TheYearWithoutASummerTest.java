package jquanta.climate.exercises.level3;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Power;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.climate.exercises.level3.TheYearWithoutASummer.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class TheYearWithoutASummerTest {

    @Test
    public void testHazeOnTheWholeEarth() {
        Power normal = SUNLIGHT.scaleBy(1 - REFLECTS);
        assertEquals(240, normal.si, 0.5);
        assertEquals(0.021, HAZE.divide(normal).si, 0.0005);
        assertEquals(0.309, REFLECTS + HAZE.divide(SUNLIGHT).si, 0.0005);
        assertEquals(15.5, celsius(balance(normal)), 0.05);
        assertEquals(14.0, celsius(balance(normal.subtract(HAZE))), 0.05);
        assertEquals(4.4, HAZE.si / LESS_HEAT_PER_DEGREE, 0.05);
    }

    @Test
    public void testHazeFades() {
        assertEquals(91, thickest().getInUnit(Duration.Unit.day), 0.5);
        assertEquals(5, haze(thickest()).si, 1e-9);
        assertEquals(2.6, haze(years(1)).si, 0.05);
        assertEquals(1.0, haze(years(2)).si, 0.05);
        assertEquals(0.4, haze(years(3)).si, 0.05);
        assertEquals(0.1, haze(years(4)).si, 0.05);
    }

    @Test
    public void testColdest() {
        assertColdest(-3.37, 0.6, ONLY_AIR);
        assertColdest(-0.62, 2.3, WITH_SEA);
        assertColdest(-0.55, 1.9, WITH_DEEP_SEA);
    }

    private static void assertColdest(double degrees, double afterYears, Planet planet) {
        Climate coldest = coldest(simulate(planet));
        assertEquals(degrees, coldest.surface().si, 0.006);
        assertEquals(afterYears, coldest.time().divide(years(1)).si, 0.05);
    }

    @Test
    public void testSummers() {
        List<Climate> path = simulate(WITH_DEEP_SEA);
        double[] expected = {-0.14, -0.51, -0.54, -0.48, -0.39, -0.31};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], summer(path, 1815 + i).si, 0.006);
        }
        assertEquals(-0.10, path.getLast().surface().si, 0.006);
        assertEquals(-0.02, path.getLast().deep().si, 0.001);
    }

    /** Extra challenge: Pinatubo took away half as much. */
    @Test
    public void testHalfAsBig() {
        assertEquals(-0.28, coldest(simulate(WITH_DEEP_SEA, 10, time -> haze(time).scaleBy(0.5))).surface().si, 0.005);
    }

    /** Extra challenge: a Tambora every year. */
    @Test
    public void testEveryYear() {
        List<Climate> path = simulate(WITH_DEEP_SEA, 51, TheYearWithoutASummer::everyYear);
        assertEquals(-0.8, average(path, 1), 0.05);
        assertEquals(-3.2, average(path, 10), 0.05);
        assertEquals(-3.8, average(path, 50), 0.05);
        // The hazes overlap: on average, together they take away more than 5 watts
        double haze = 0;
        for (int day = 0; day < 365; day++) {
            haze += everyYear(years(20).add(days(day))).si / 365;
        }
        assertEquals(6.4, haze, 0.05);
        assertEquals(5.7, haze / LESS_HEAT_PER_DEGREE, 0.05);
    }

    /** Extra challenge: 50 years of spraying, and then a sudden stop. */
    @Test
    public void testMakeAVolcano() {
        List<Climate> path = simulate(WITH_DEEP_SEA, 80, TheYearWithoutASummer::spray);
        assertEquals(-2.5, after(path, 10), 0.05);
        assertEquals(-3.0, after(path, 50), 0.05);
        assertEquals(-1.3, after(path, 55), 0.05);
        assertEquals(-0.6, after(path, 60), 0.05);
        // The Earth warms by 0.27 degrees in 10 years now
        assertEquals(9, (after(path, 60) - after(path, 50)) / 0.27, 0.5);
    }
}
