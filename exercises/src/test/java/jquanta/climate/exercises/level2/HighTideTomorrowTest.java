package jquanta.climate.exercises.level2;

import jquanta.climate.coast.SeaLevel;
import jquanta.climate.exercises.level2.HighTideTomorrow.Wave;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static jquanta.climate.exercises.level2.HighTideTomorrow.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in HighTideTomorrow. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class HighTideTomorrowTest {

    /** A small sea: a bump of 3 centimeters, and a high tide of 9 that stays at the top for two moments. */
    private static final List<SeaLevel> SMALL = sea(0, 3, 2, 5, 9, 9, 4, 1, 0);

    /** A sea that is a perfect wave of 12 hours, 100 centimeters high, around an average of 20. Its first top is after 3 hours. */
    private static final List<SeaLevel> PERFECT = sea(IntStream.range(0, 144)
            .mapToDouble(i -> 20 + 100 * Math.sin(2 * Math.PI * i / 72)).toArray());

    @Disabled("Step 1: remove this line")
    @Test
    public void testHighTides() {
        assertNotNull(highTides(SMALL, 1), "highTides still returns null");
        assertEquals(List.of(SMALL.get(1), SMALL.get(4)), highTides(SMALL, 1));
        // The bump isn't higher than everything around it. Of the two moments at the top, the first one counts
        assertEquals(List.of(SMALL.get(4)), highTides(SMALL, 3));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testAverageHours() {
        // Ten minutes, and then twenty: 15 on average
        assertEquals(0.25, averageHours(List.of(SMALL.get(0), SMALL.get(1), SMALL.get(3))), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testAverage() {
        assertEquals(33 / 9.0, average(SMALL), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testFindWave() {
        Wave wave = findWave(PERFECT, 12);

        assertNotNull(wave, "findWave still returns null");
        assertEquals(12, wave.hours());
        assertEquals(100, wave.height(), 1e-6);
        assertEquals(100, wave.at(START.plusHours(3)), 1e-6);
        // There is no wave of 8 hours in this sea
        assertEquals(0, findWave(PERFECT, 8).height(), 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testPredict() {
        List<Wave> waves = List.of(new Wave(12, 100, 0), new Wave(24, 10, 0));
        assertEquals(5 + 100 + 10, predict(5, waves, START), 1e-6);
        assertEquals(5 - 100, predict(5, waves, START.plusHours(6)), 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testAverageMiss() {
        // 5 too much and 5 too little is 5 wrong, and not 0
        assertEquals(5, averageMiss(sea(10, 20), level -> 15), 1e-9);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testHighTidesOn() {
        List<Wave> waves = List.of(new Wave(12, 0, 100));
        List<LocalDateTime> highs = highTidesOn(LocalDate.of(2023, 12, 2), 20, waves);
        assertNotNull(highs, "highTidesOn still returns null");
        assertEquals(List.of(LocalDateTime.of(2023, 12, 2, 3, 0), LocalDateTime.of(2023, 12, 2, 15, 0)), highs);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testSurge() {
        SeaLevel level = new SeaLevel(START, new Length(150, Length.Unit.cm), new Length(-50, Length.Unit.cm));
        assertNotNull(surge(level), "surge still returns null");
        assertEquals(2, surge(level).si, 1e-9);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testHighest() {
        assertEquals(9, cm(highest(SMALL, level -> cm(level.measured())).measured()), 1e-9);
        // The highest of all numbers with a minus is the lowest sea
        assertEquals(0, cm(highest(SMALL, level -> -cm(level.measured())).measured()), 1e-9);
    }

    /** A sea with these heights in centimeters, every ten minutes, and without a tide. */
    private static List<SeaLevel> sea(double... heights) {
        return IntStream.range(0, heights.length).mapToObj(i -> new SeaLevel(START.plusMinutes(10L * i),
                new Length(heights[i], Length.Unit.cm), new Length(0, Length.Unit.cm))).toList();
    }
}
