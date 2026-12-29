package jquanta.climate.storms;

import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StormsTest {

    private static final List<HurricaneTrack> STORMS = HurricaneTrack.fromResource("/storms.csv");
    private static final LocalDateTime START = LocalDateTime.of(2001, 8, 1, 6, 0);

    @Test
    public void testTracks() {
        assertEquals(List.of("Anna", "Bob"), STORMS.stream().map(HurricaneTrack::name).toList());
        HurricaneTrack anna = HurricaneTrack.find(STORMS, "anna", 2001);
        assertEquals(3, anna.fixes().size());
        HurricaneTrack.Fix last = anna.fixes().getLast();
        assertEquals(START.plusHours(12), last.time());
        assertEquals(new GeoPlace(12, -52.5), last.place());
        assertEquals(70, last.wind().getInUnit(Speed.Unit.kt), 1e-9);
        assertTrue(last.tropical());
        assertFalse(anna.fixes().getFirst().tropical());
        assertThrows(IllegalArgumentException.class, () -> HurricaneTrack.find(STORMS, "Anna", 2002));
    }

    @Test
    public void testAt() {
        HurricaneTrack anna = STORMS.getFirst();
        assertEquals(new GeoPlace(11, -51), anna.at(START.plusHours(6)).orElseThrow().place());
        assertTrue(anna.at(START.plusHours(3)).isEmpty());
        assertTrue(anna.at(START.minusHours(1)).isEmpty());
        assertTrue(anna.at(START.minusHours(6)).isEmpty());
        assertTrue(anna.at(START.plusHours(18)).isEmpty());
        assertEquals(2, anna.road(START, START.plusHours(6)).places().size());
    }

    @Test
    public void testPressureField() {
        PressureField field = PressureField.fromResource("/fields.csv").getFirst();
        assertEquals(LocalDateTime.of(2001, 8, 1, 12, 0), field.time());
        assertEquals(4400, field.heightAt(new GeoPlace(12, -52)).si(), 1e-9);
        assertEquals(4320, field.heightAt(new GeoPlace(10, -50)).si(), 1e-9);
        assertEquals(4365, field.heightAt(new GeoPlace(10.5, -50.5)).si(), 1e-9);
        assertEquals(10, field.bounds().south(), 1e-9);
        assertEquals(-50, field.bounds().east(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> field.heightAt(new GeoPlace(9.9, -51)));
        assertThrows(IllegalArgumentException.class, () -> field.heightAt(new GeoPlace(11, -49.9)));
        assertThrows(IllegalArgumentException.class, () -> PressureField.fromResource("/nothing.csv"));
    }

    @Test
    public void testCoriolis() {
        assertEquals(0, Coriolis.parameter(0), 1e-15);
        assertEquals(1.03e-4, Coriolis.parameter(45), 1e-6);
        assertEquals(-Coriolis.parameter(20), Coriolis.parameter(-20), 1e-15);
        assertEquals(1.03e-3, Coriolis.push(new Speed(10, Speed.Unit.m_s), -45).si(), 1e-5);
    }
}
