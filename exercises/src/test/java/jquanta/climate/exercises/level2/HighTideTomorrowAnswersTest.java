package jquanta.climate.exercises.level2;

import jquanta.climate.coast.SeaLevel;
import jquanta.climate.exercises.level2.HighTideTomorrow.Wave;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

import static jquanta.climate.exercises.level2.HighTideTomorrow.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the solution, and the answers that the assignment mentions.
 */
public class HighTideTomorrowAnswersTest {

    private static final List<SeaLevel> HIGHS = highTides(DECEMBER, 18);
    private static final double AVERAGE = average(LEARN);
    private static final Wave THE_MOON = findWave(LEARN, MOON);
    private static final Wave THE_SUN = findWave(LEARN, SUN);
    private static final List<Wave> BOTH = List.of(THE_MOON, THE_SUN);

    @Test
    public void testTheFiles() {
        assertEquals(4_464, DECEMBER.size());
        assertEquals(288, FLOOD.size());
        assertEquals(705, EXPERTS.size());
        // No gaps
        assertEquals(LocalDateTime.of(2023, 12, 31, 23, 50), DECEMBER.getLast().time());
        for (int i = 0; i < DECEMBER.size(); i++) {
            assertEquals(START.plusMinutes(10L * i), DECEMBER.get(i).time());
        }
        for (int i = 0; i < FLOOD.size(); i++) {
            assertEquals(LocalDateTime.of(1953, 1, 25, 0, 40).plusHours(i), FLOOD.get(i).time());
        }
    }

    @Test
    public void testStep1() {
        assertEquals(64, highTides(DECEMBER, 1).size());
        assertEquals(60, highTides(DECEMBER, 6).size());
        assertEquals(60, HIGHS.size());
        assertEquals(6, HIGHS.stream().filter(high -> high.time().isBefore(START.plusDays(3))).count());
        List<SeaLevel> wrong = new ArrayList<>(highTides(DECEMBER, 1));
        wrong.removeAll(HIGHS);
        assertEquals(List.of("20 December 14:00 -127", "21 December 21:30 347", "22 December 3:50 2", "31 December 11:00 -196"),
                wrong.stream().map(level -> clock(level.time()) + " " + Math.round(cm(level.measured()))).toList());
    }

    @Test
    public void testStep2() {
        assertEquals(12.42, averageHours(HIGHS), 0.005);
        // 24 hours and 50 minutes
        assertEquals(24 + 50 / 60.0, 2 * averageHours(HIGHS), 0.01);
        // In a week: 14 high tides are almost 6 hours more than 7 days
        assertEquals(5.9, 14 * MOON - 7 * 24, 0.05);
        assertEquals(13, minutesWrong(HIGHS, 2), 0.5);
        assertEquals(60, mostMinutesWrong(HIGHS, 2), 0.5);
        assertEquals(40, minutesWrong(HIGHS, 14), 0.5);
        assertEquals(87, mostMinutesWrong(HIGHS, 14), 0.5);
    }

    @Test
    public void testStep3() {
        assertEquals(17, AVERAGE, 0.5);
        assertEquals(170, THE_MOON.height(), 0.5);
        assertWrong(30, 45, List.of(THE_MOON));
    }

    @Test
    public void testStep4() {
        assertEquals(31, THE_SUN.height(), 0.5);
        assertWrong(24, 40, BOTH);
        assertEquals(19, averageMiss(LEARN, level -> cm(level.tide())), 0.5);
        assertEquals(35, averageMiss(TEST, level -> cm(level.tide())), 0.5);
        // A whole round of spring tide and neap tide, and the days to learn from
        double round = 1 / (1 / SUN - 1 / MOON) / 24;
        assertEquals(14.8, round, 0.05);
        assertEquals(round, hoursBetween(START, END_OF_LEARNING) / 24, 0.01);
    }

    @Test
    public void testSpringTideComesAfterNewAndFullMoon() {
        LocalDateTime newMoon = LocalDateTime.of(2023, 12, 13, 0, 32);
        LocalDateTime fullMoon = LocalDateTime.of(2023, 12, 27, 1, 33);
        LocalDateTime first = highest(HIGHS.stream().filter(high -> high.time().getDayOfMonth() > 7
                && high.time().getDayOfMonth() < 21).toList(), HighTideTomorrowAnswersTest::ofBoth).time();
        LocalDateTime second = highest(HIGHS.stream().filter(high -> high.time().getDayOfMonth() > 21).toList(),
                HighTideTomorrowAnswersTest::ofBoth).time();
        assertEquals(1.5, hoursBetween(newMoon, first) / 24, 0.6);
        assertEquals(1.5, hoursBetween(fullMoon, second) / 24, 0.6);
        // And neap tide is around 6 and 21 December
        Comparator<SeaLevel> byBoth = Comparator.comparingDouble(HighTideTomorrowAnswersTest::ofBoth);
        assertEquals(6, HIGHS.stream().filter(high -> high.time().getDayOfMonth() < 14).min(byBoth).orElseThrow()
                .time().getDayOfMonth());
        assertEquals(21, HIGHS.stream().filter(high -> high.time().getDayOfMonth() > 14).min(byBoth).orElseThrow()
                .time().getDayOfMonth());
    }

    @Test
    public void testStep5() {
        assertEquals("0:10 and 12:30", times(LocalDate.of(2023, 12, 25)));
        assertEquals(List.of("25 December 0:20", "25 December 12:30"), HIGHS.stream().map(high -> clock(high.time()))
                .filter(time -> time.startsWith("25 ")).toList());
        LocalDate tomorrow = LocalDate.of(2026, 12, 30);
        assertEquals("6:30 and 19:00", times(tomorrow));
        assertEquals(EXPERTS.stream().filter(time -> time.toLocalDate().equals(tomorrow)).toList(),
                highTidesOn(tomorrow, AVERAGE, BOTH));
        assertEquals(26, minutesWrong(EXPERTS, AVERAGE, BOTH), 0.5);
    }

    @Test
    public void testStep6() {
        assertMoment("21 December 20:10", 304, 128, 176, highest(DECEMBER, level -> cm(surge(level))));
        assertMoment("21 December 21:50", 348, 178, 170, highest(DECEMBER, level -> cm(level.measured())));
        assertMoment("31 January 23:40", 203, -118, 321, highest(FLOOD, level -> cm(surge(level))));
        assertMoment("1 February 3:40", 453, 205, 248, highest(FLOOD, level -> cm(level.measured())));
        assertEquals(526, worstCase(FLOOD), 0.5);
        // The highest surge came two hours after low tide
        SeaLevel low = highest(FLOOD.stream().filter(level -> level.time().isAfter(LocalDateTime.of(1953, 1, 31, 16, 0))
                && level.time().isBefore(LocalDateTime.of(1953, 2, 1, 4, 0))).toList(), level -> -cm(level.tide()));
        assertEquals("31 January 21:40", clock(low.time()));
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(34, minutesWrong(EXPERTS, AVERAGE, List.of(THE_MOON)), 0.5);
        List<Wave> waves = new ArrayList<>(BOTH);
        waves.add(findWave(LEARN, MOON / 2));
        assertWrong(23, 39, waves);
        waves.add(findWave(LEARN, 12.6583));
        assertWrong(70, 86, waves);
        // After so many days, these two waves are one whole wave apart: almost 28
        assertEquals(27.6, 1 / (1 / MOON - 1 / 12.6583) / 24, 0.1);
        assertEquals("3.1", String.format(Locale.ENGLISH, "%.1f", hourlyLoss(false)));
        assertEquals(11, hourlyLoss(true), 0.5);
    }

    @Test
    public void testTheWindows() {
        assertNotNull(seaChart("Sea", 1, 4));
        assertNotNull(waveChart("Waves", 1, 4, AVERAGE, BOTH));
        assertNotNull(highTideChart(HIGHS, AVERAGE, THE_MOON, THE_SUN));
        assertNotNull(surgeChart("Surge", FLOOD, LocalDate.of(1953, 1, 31)));
    }

    private static double ofBoth(SeaLevel high) {
        return predict(AVERAGE, BOTH, high.time());
    }

    private static String times(LocalDate day) {
        return String.join(" and ", highTidesOn(day, AVERAGE, BOTH).stream()
                .map(time -> time.getHour() + ":" + String.format("%02d", time.getMinute())).toList());
    }

    private static void assertWrong(double learn, double test, List<Wave> waves) {
        ToDoubleFunction<SeaLevel> forecast = level -> predict(AVERAGE, waves, level.time());
        assertEquals(learn, averageMiss(LEARN, forecast), 0.5);
        assertEquals(test, averageMiss(TEST, forecast), 0.5);
    }

    private static void assertMoment(String time, double sea, double tide, double surge, SeaLevel level) {
        assertEquals(time, clock(level.time()));
        assertEquals(sea, cm(level.measured()), 0.5);
        assertEquals(tide, cm(level.tide()), 0.5);
        assertEquals(surge, cm(surge(level)), 0.5);
    }
}
