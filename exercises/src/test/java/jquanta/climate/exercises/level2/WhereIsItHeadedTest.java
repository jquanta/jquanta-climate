package jquanta.climate.exercises.level2;

import jquanta.climate.exercises.level2.WhereIsItHeaded.Moment;
import jquanta.climate.exercises.level2.WhereIsItHeaded.Movement;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.climate.exercises.level2.WhereIsItHeaded.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in WhereIsItHeaded. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhereIsItHeadedTest {

    private static final Moment ON_FRIDAY = moment(KATRINA, FRIDAY);

    @Disabled("Step 1: remove this line")
    @Test
    public void testStraightOn() {
        GeoPlace place = WhereIsItHeaded.straightOn(ON_FRIDAY);

        assertNotNull(place, "straightOn still returns null");
        // In 12 hours, it went half a degree to the south, so in 24 hours one degree
        assertEquals(23.9, place.latitude(), 1e-6);
        assertEquals(-85.18, place.longitude(), 0.01);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testMistake() {
        // On Saturday, it was at 24.5 degrees north. This forecast is one degree further north: 111 km
        Length mistake = WhereIsItHeaded.mistake(moment -> new GeoPlace(25.5, -85.3), ON_FRIDAY);

        assertNotNull(mistake, "mistake still returns null");
        assertEquals(111.2, mistake.getInUnit(Length.Unit.km), 0.1);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testLikeThis() {
        List<Moment> old = WhereIsItHeaded.likeThis(ON_FRIDAY);

        assertNotNull(old, "likeThis still returns null");
        assertFalse(old.isEmpty(), "There are such storms");
        for (Moment moment : old) {
            assertTrue(moment.storm().year() < 2005, "This storm is not from an earlier year");
            assertTrue(moment.now().place().distanceTo(ON_FRIDAY.now().place()).lt(NEAR_IN_HISTORY), "This storm is too far away");
            assertTrue(moment.last12Hours().angleTo(ON_FRIDAY.last12Hours()) < 45, "This storm goes another way");
        }
        assertEquals(22, old.size());
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testAsInHistory() {
        GeoPlace place = WhereIsItHeaded.asInHistory(ON_FRIDAY);

        assertNotNull(place, "asInHistory still returns null");
        assertEquals(25.93, place.latitude(), 0.01);
        assertEquals(-86.35, place.longitude(), 0.01);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testWind() {
        Movement wind = WhereIsItHeaded.wind(ON_FRIDAY);

        assertNotNull(wind, "wind still returns null");
        assertTrue(wind.east().si < 0, "The low pressure is in the south. So the wind goes to the west");
        assertEquals(-155, wind.east().getInUnit(Length.Unit.km), 1);
        assertEquals(-67, wind.north().getInUnit(Length.Unit.km), 1);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testWithTheWind() {
        GeoPlace place = WhereIsItHeaded.withTheWind(ON_FRIDAY);

        assertNotNull(place, "withTheWind still returns null");
        assertEquals(24.30, place.latitude(), 0.01);
        assertEquals(-84.12, place.longitude(), 0.01);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testMiddle() {
        GeoPlace place = WhereIsItHeaded.middle(ON_FRIDAY);

        assertNotNull(place, "middle still returns null");
        assertEquals(24.71, place.latitude(), 0.02);
        assertEquals(-85.22, place.longitude(), 0.02);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testAverageMistake() {
        Forecast exact = moment -> moment.tomorrow().place();
        Forecast wrong = moment -> new GeoPlace(moment.tomorrow().place().latitude() + 1, moment.tomorrow().place().longitude());
        List<Moment> two = List.of(ON_FRIDAY, moment(KATRINA, FRIDAY.plusDays(1)));

        assertNotNull(WhereIsItHeaded.averageMistake(exact, two), "averageMistake still returns null");
        assertEquals(0, WhereIsItHeaded.averageMistake(exact, two).si, 1e-3);
        assertEquals(111.2, WhereIsItHeaded.averageMistake(wrong, two).getInUnit(Length.Unit.km), 0.1);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testCone() {
        // Wrong by 1, 2 and 3 degrees: two out of three are within 2 degrees, or a bit more
        List<Moment> days = List.of(ON_FRIDAY, moment(KATRINA, FRIDAY.plusDays(1)), moment(KATRINA, FRIDAY.plusDays(2)));
        Forecast worse = moment -> new GeoPlace(moment.tomorrow().place().latitude() + 1 + days.indexOf(moment),
                moment.tomorrow().place().longitude());
        Length cone = WhereIsItHeaded.cone(worse, days);

        assertNotNull(cone, "cone still returns null");
        double degrees = cone.getInUnit(Length.Unit.km) / 111.195;
        assertTrue(degrees > 1.99 && degrees < 3.01, "Your answer is " + degrees + " degrees");
    }
}
