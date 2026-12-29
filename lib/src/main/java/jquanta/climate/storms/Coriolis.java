package jquanta.climate.storms;

import org.djunits.quantity.Acceleration;
import org.djunits.quantity.Speed;

/// What the turning Earth does to everything that moves over it, such as the wind: seen from the ground, it bends to the right in
/// the north, and to the left in the south. See [Coriolis force](https://en.wikipedia.org/wiki/Coriolis_force).
public final class Coriolis {

    /// The Earth turns once in 23 hours, 56 minutes and 4 seconds, compared to the stars. In radians per second.
    public static final double TURN = 2 * Math.PI / 86_164;

    private Coriolis() {
    }

    /// How strongly it bends at this latitude, for every meter per second, in 1/s. It is zero at the equator, and largest at the
    /// poles. South of the equator, it is less than zero.
    ///
    /// @param latitude in degrees
    public static double parameter(double latitude) {
        return 2 * TURN * Math.sin(Math.toRadians(latitude));
    }

    /// How strongly something with this speed is pushed to the side.
    ///
    /// @param latitude in degrees
    public static Acceleration push(Speed speed, double latitude) {
        return new Acceleration(Math.abs(parameter(latitude)) * speed.si(), Acceleration.Unit.m_s2);
    }
}
