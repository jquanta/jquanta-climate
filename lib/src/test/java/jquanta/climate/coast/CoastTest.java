package jquanta.climate.coast;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CoastTest {

    /** 10 meters high from the foot to the top, 2 meters wide, and on both sides 1 in 2. */
    private static final Dike DIKE = new Dike(meters(8), meters(-2), meters(2), 0.5, 0.5);

    @Test
    public void testSizeAndMass() {
        assertEquals(10 * 2 + 2 * (10 * 20 / 2.0), DIKE.area().si(), 1e-9);
        assertEquals(220 * 1900, DIKE.massOfOneMeter().si(), 1e-6);
        assertEquals(220 * 1900 * 9.81 / 2, DIKE.neededToSlide().si(), 1e-3);
    }

    @Test
    public void testPush() {
        assertEquals(4, DIKE.depth(meters(2)).si(), 1e-9);
        assertEquals(1025 * 9.81 * 8, DIKE.pushOnOneMeter(meters(2)).si(), 1e-6);
        // Twice as deep: four times as hard
        assertEquals(4, DIKE.pushOnOneMeter(meters(6)).si() / DIKE.pushOnOneMeter(meters(2)).si(), 1e-9);
    }

    @Test
    public void testARarerStormIsHigher() {
        for (int i = 1; i < StormSurge.VLISSINGEN.size(); i++) {
            StormSurge before = StormSurge.VLISSINGEN.get(i - 1);
            StormSurge after = StormSurge.VLISSINGEN.get(i);
            assertTrue(after.onceInYears() > before.onceInYears());
            assertTrue(after.level().gt(before.level()));
        }
        assertEquals(4.40, StormSurge.VLISSINGEN.get(8).level().si(), 1e-9);
    }

    @Test
    public void testReadTheSea() {
        List<SeaLevel> levels = SeaLevel.fromResource("/coast/sea.csv");
        assertEquals(3, levels.size());
        assertEquals(LocalDateTime.of(2023, 12, 1, 0, 10), levels.get(1).time());
        assertEquals(-0.87, levels.get(1).measured().si(), 1e-9);
        assertEquals(-0.99, levels.get(1).tide().si(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> SeaLevel.fromResource("/coast/no_tide.csv"));
        assertThrows(IllegalArgumentException.class, () -> SeaLevel.fromResource("/coast/no_unit.csv"));
        assertThrows(IllegalArgumentException.class, () -> SeaLevel.fromResource("/coast/no_file.csv"));
    }

    private static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }
}
