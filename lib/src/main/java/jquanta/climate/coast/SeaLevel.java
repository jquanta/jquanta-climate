package jquanta.climate.coast;

import jquanta.climate.Resources;
import org.djunits.quantity.Length;

import java.time.LocalDateTime;
import java.util.List;

/// How high the sea was at one moment, and how high the tide alone would make it. The difference is what the weather did.
///
/// @param time     the time on the clock, in the winter of that place
/// @param measured how high the sea really was, above NAP: about the average height of the sea
/// @param tide     how high the sea would be with only the Moon and the Sun, calculated by experts
public record SeaLevel(LocalDateTime time, Length measured, Length tide) {

    /// Reads the heights from a file. On every line are the time, such as 2023-12-01T00:10, the measured height and the tide, both
    /// in centimeters.
    ///
    /// @param file such as "/data/netherlands/rijkswaterstaat/sea_vlissingen_december_2023.csv"
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line doesn't have three parts
    public static List<SeaLevel> fromResource(String file) {
        return Resources.parts(file, 3).stream()
                .map(parts -> new SeaLevel(LocalDateTime.parse(parts[0]), centimeters(parts[1]), centimeters(parts[2]))).toList();
    }

    private static Length centimeters(String number) {
        return new Length(Double.parseDouble(number), Length.Unit.cm);
    }
}
