package jquanta.climate.coast;

import org.djunits.quantity.Area;
import org.djunits.quantity.Force;
import org.djunits.quantity.Length;
import org.djunits.quantity.Mass;

/// A dike, cut through from the sea to the land. All heights are above NAP: about the average height of the sea.
///
/// @param crest      the top of the dike
/// @param foot       where the dike begins, on the bottom of the sea. That is less than zero
/// @param crestWidth how wide the top is
/// @param outerSlope how steep it is on the side of the sea: 0.25 goes up 1 meter in every 4 meters
/// @param innerSlope how steep it is on the side of the land
public record Dike(Length crest, Length foot, Length crestWidth, double outerSlope, double innerSlope) {

    /// A dike like the one of Westkapelle, in the south west of the Netherlands. The top is 12.60 meters high on average, and
    /// the slope at the sea is between 1 in 4.4 and 1 in 6.6: see the
    /// [plan](https://acpt.deltaexpertise.hz.nl/images/4/4f/Kustversterkingsplan_Westkapelse_Zeedijk.pdf) to make it stronger, in
    /// Dutch. The foot, the width and the slope at the land are our choice.
    public static final Dike WESTKAPELLE = new Dike(new Length(12.60, Length.Unit.m), new Length(-3.60, Length.Unit.m),
            new Length(5, Length.Unit.m), 1.0 / 6, 1.0 / 3);

    /// One cubic meter of seawater, in kilograms.
    private static final double SEAWATER = 1025;
    /// One cubic meter of wet sand and clay, in kilograms.
    private static final double GROUND = 1900;
    private static final double GRAVITY = 9.81;
    /// Sand slides over sand when you push with about half of its weight.
    private static final double FRICTION = 0.5;

    /// How deep the sea is at the foot of the dike.
    public Length depth(Length level) {
        return level.subtract(foot);
    }

    /// The size of the dike when you cut through it.
    public Area area() {
        double height = crest.subtract(foot).si();
        return new Area(height * crestWidth.si() + height * height / 2 * (1 / outerSlope + 1 / innerSlope), Area.Unit.m2);
    }

    /// The sand and the clay in one meter of the dike.
    public Mass massOfOneMeter() {
        return new Mass(area().si() * GROUND, Mass.Unit.kg);
    }

    /// How hard the sea pushes sideways against one meter of the dike, if the water comes to this level. On the other side, it
    /// is dry. At the bottom, it pushes the hardest, and at the top not at all.
    public Force pushOnOneMeter(Length level) {
        double depth = depth(level).si();
        return new Force(SEAWATER * GRAVITY * depth * depth / 2, Force.Unit.N);
    }

    /// How hard you must push against one meter of the dike before it slides away. It is an estimate: the friction depends on the
    /// ground, and on the water in it.
    public Force neededToSlide() {
        return new Force(massOfOneMeter().si() * GRAVITY * FRICTION, Force.Unit.N);
    }
}
