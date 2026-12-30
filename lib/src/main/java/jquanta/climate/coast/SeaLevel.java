package jquanta.climate.coast;

import jquanta.climate.Resources;
import jquanta.units.Column;
import org.djunits.quantity.Length;

import java.time.LocalDateTime;
import java.util.List;

/// How high the sea was at one moment, and how high the tide alone would make it. The difference is what the weather did.
///
/// @param time     the time on the clock, in the winter of that place
/// @param measured how high the sea really was, above NAP: about the average height of the sea
/// @param tide     how high the sea would be with only the Moon and the Sun, calculated by experts
public record SeaLevel(LocalDateTime time, Length measured, Length tide) {

    /// Reads the heights from a file. The first line has the names of the three columns, with the unit of the heights, such as
    /// "time, measured (cm), tide (cm)". On every other line are the time, such as 2023-12-01T00:10, the measured height and the
    /// tide.
    ///
    /// @param file such as "/data/netherlands/rijkswaterstaat/sea_vlissingen_december_2023.csv"
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line doesn't have three parts, or if a height has no
    /// unit of length
    public static List<SeaLevel> fromResource(String file) {
        List<String[]> lines = Resources.parts(file, 3);
        Column measured = Column.of(lines.getFirst()[1]);
        Column tide = Column.of(lines.getFirst()[2]);
        return lines.stream().skip(1).map(parts -> new SeaLevel(LocalDateTime.parse(parts[0]),
                measured.read(parts[1], Length.class), tide.read(parts[2], Length.class))).toList();
    }
}
