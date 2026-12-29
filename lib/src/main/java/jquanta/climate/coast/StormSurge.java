package jquanta.climate.coast;

import org.djunits.quantity.Length;

import java.util.List;

/// How high the sea comes in a storm, and how rare that is.
///
/// @param onceInYears once in how many years the sea comes this high, on average. Five times a year is once in 0.2 years
/// @param level       the height of the water, above NAP: about the average height of the sea
public record StormSurge(double onceInYears, Length level) {

    /// The table of Rijkswaterstaat for Vlissingen, a town at the sea in the south west of the Netherlands. The rarest ones didn't
    /// happen since people measure: they are calculated from the others. The highest that was measured is 4.55 meters, in the
    /// night of 1 February 1953.
    /// Source: [Kenmerkende waarden kustwateren en grote
    /// rivieren](https://open.rijkswaterstaat.nl/publish/pages/31053/kenmerkende_waarden_kustwateren_en_grote_rivieren.pdf),
    /// table 6.1, in Dutch.
    public static final List<StormSurge> VLISSINGEN = List.of(centimeters(0.2, 305), centimeters(0.5, 320), centimeters(1, 330),
            centimeters(2, 350), centimeters(5, 370), centimeters(10, 385), centimeters(20, 400), centimeters(50, 425),
            centimeters(100, 440), centimeters(1000, 495), centimeters(10_000, 550));

    private static StormSurge centimeters(double onceInYears, double level) {
        return new StormSurge(onceInYears, new Length(level, Length.Unit.cm));
    }
}
