package jquanta.climate.exercises.level2;

import jquanta.climate.exercises.level2.WhereIsItHeaded.Moment;
import jquanta.climate.exercises.level2.WhereIsItHeaded.Movement;
import jquanta.climate.storms.Coriolis;
import jquanta.climate.storms.HurricaneTrack;
import jquanta.common.maps.GeoPlace;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static jquanta.climate.exercises.level2.WhereIsItHeaded.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhereIsItHeadedAnswersTest {

    private static final Moment ON_FRIDAY = moment(KATRINA, FRIDAY);
    private static final List<Moment> ALL = moments();

    @Test
    public void testTheData() {
        assertEquals(946, STORMS.size());
        assertEquals(16_636, HISTORY.size());
        assertEquals(542, ALL.size());
        Set<String> names = new HashSet<>();
        ALL.forEach(moment -> names.add(moment.storm().name()));
        assertEquals(15, names.size());
    }

    @Test
    public void testStep2() {
        List<Moment> old = likeThis(ON_FRIDAY);
        assertEquals(22, old.size());
        assertTrue(old.stream().anyMatch(moment -> moment.storm().name().equals("Betsy") && moment.storm().year() == 1965));
        assertTrue(old.stream().anyMatch(moment -> moment.storm().name().equals("Andrew") && moment.storm().year() == 1992));
        // Most of them turned more to the north
        assertTrue(old.stream().filter(moment -> moment.nextDay().north().si > 0).count() > 11);
    }

    @Test
    public void testStep3() {
        double[] heights = {4444, 4435, 4428, 4442};
        for (int i = 0; i < 4; i++) {
            assertEquals(heights[i], field(ON_FRIDAY).heightAt(around(ON_FRIDAY, 90 * i)).si, 0.5);
        }
        Movement wind = wind(ON_FRIDAY);
        assertEquals(-1.8, wind.east().si / DAY.si, 0.05);
        assertEquals(-0.8, wind.north().si / DAY.si, 0.05);
        assertNotNull(map(ON_FRIDAY));
    }

    /** It stays, straight on, as in history, with the wind. */
    @Test
    public void testStep1And4() {
        row(0, 276, 68, 191, 121);
        row(1, 387, 191, 71, 260);
        row(2, 543, 399, 281, 321);
        row(3, 698, 231, 284, 150);
    }

    private static void row(int days, double... mistakes) {
        Moment moment = moment(KATRINA, FRIDAY.plusDays(days));
        List<Forecast> forecasts = List.copyOf(FORECASTS.values());
        for (int i = 0; i < mistakes.length; i++) {
            assertEquals(mistakes[i], km(mistake(forecasts.get(i), moment)), 0.5);
        }
    }

    @Test
    public void testStep5() {
        double[] mistakes = {494, 183, 240, 181, 165};
        List<Forecast> forecasts = List.copyOf(FORECASTS.values());
        for (int i = 0; i < mistakes.length; i++) {
            assertEquals(mistakes[i], km(averageMistake(forecasts.get(i), ALL)), 0.5);
        }
        assertEquals(167, average("Joaquin", WhereIsItHeaded::withTheWind), 0.5);
        assertEquals(250, average("Joaquin", WhereIsItHeaded::straightOn), 0.5);
        assertEquals(441, average("Sandy", WhereIsItHeaded::withTheWind), 0.5);
        assertEquals(310, average("Sandy", WhereIsItHeaded::straightOn), 0.5);
    }

    private static double average(String name, Forecast forecast) {
        return km(averageMistake(forecast, ALL.stream().filter(moment -> moment.storm().name().equals(name)).toList()));
    }

    @Test
    public void testStep6() {
        assertEquals(168, km(cone(WhereIsItHeaded::middle, ALL)), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        Forecast trustTheBest = moment -> {
            GeoPlace now = moment.now().place();
            return Movement.between(now, straightOn(moment)).times(2).plus(Movement.between(now, asInHistory(moment)))
                    .plus(wind(moment).times(2)).times(0.2).from(now);
        };
        assertEquals(161, km(averageMistake(trustTheBest, ALL)), 0.6);
        Forecast sixHours = moment -> Movement.between(moment.storm().at(moment.now().time().minusHours(6)).orElseThrow().place(),
                moment.now().place()).times(4).from(moment.now().place());
        assertEquals(167, km(averageMistake(sixHours, ALL)), 0.5);
        assertTrue(Coriolis.parameter(-20) < 0);
    }

    /** Straight on, as in history, with the wind, and the middle of the three. */
    @Test
    public void testYourOwnStorm() {
        storm("Irma", 144, 232, 160, 138);
        storm("Dorian", 170, 217, 198, 164);
        storm("Sandy", 310, 344, 441, 335);
        // How often is the middle the best of the four, and how often is it worse than all three?
        Set<String> names = new HashSet<>();
        ALL.forEach(moment -> names.add(moment.storm().name()));
        int best = 0;
        for (String name : names) {
            double middle = average(name, WhereIsItHeaded::middle);
            double lowest = Math.min(average(name, WhereIsItHeaded::straightOn),
                    Math.min(average(name, WhereIsItHeaded::asInHistory), average(name, WhereIsItHeaded::withTheWind)));
            double highest = Math.max(average(name, WhereIsItHeaded::straightOn),
                    Math.max(average(name, WhereIsItHeaded::asInHistory), average(name, WhereIsItHeaded::withTheWind)));
            assertTrue(middle < highest, name);
            best += middle < lowest ? 1 : 0;
        }
        assertEquals(8, best);
        // On her last day at sea, Sandy went to the west
        HurricaneTrack sandy = HurricaneTrack.find(STORMS, "Sandy", 2012);
        LocalDateTime lastDay = LocalDateTime.of(2012, 10, 29, 0, 0);
        assertTrue(sandy.at(lastDay.plusDays(1)).orElseThrow().place().longitude()
                < sandy.at(lastDay).orElseThrow().place().longitude() - 1);
    }

    private static void storm(String name, double straightOn, double history, double wind, double middle) {
        assertEquals(straightOn, average(name, WhereIsItHeaded::straightOn), 0.5);
        assertEquals(history, average(name, WhereIsItHeaded::asInHistory), 0.5);
        assertEquals(wind, average(name, WhereIsItHeaded::withTheWind), 0.5);
        assertEquals(middle, average(name, WhereIsItHeaded::middle), 0.5);
    }
}
