package jquanta.climate.storms;

import jquanta.climate.Resources;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Length;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/// The pressure high in the air, around one storm at one moment. It tells how high you have to climb until the pressure is 600
/// hectopascal, about 60% of that at the sea. Where that is high, there is a lot of air below you: a high-pressure area. Where
/// it is low, there is a low-pressure area. So it is a landscape of air, with hills and valleys.
///
/// Weather forecasters use such maps every day, because high up there are no mountains and no waves in the way of the wind.
///
/// @param time    in UTC, the time in Greenwich
/// @param north   the latitude of the first row
/// @param west    the longitude of the first number in each row
/// @param step    the degrees between two rows, and between two numbers in a row
/// @param heights in meters: the north row first, and every row from west to east
public record PressureField(LocalDateTime time, double north, double west, double step, List<List<Double>> heights) {

    /// The height at this place. Between the numbers of the file, it goes in a straight line.
    ///
    /// @throws IllegalArgumentException if the place is outside the field
    public Length heightAt(GeoPlace place) {
        double row = (north - place.latitude()) / step;
        double column = (place.longitude() - west) / step;
        if (!(row >= 0 && column >= 0 && row <= heights.size() - 1 && column <= heights.getFirst().size() - 1)) {
            throw new IllegalArgumentException(place + " is outside this field: " + bounds());
        }
        int above = Math.min((int) row, heights.size() - 2);
        int left = Math.min((int) column, heights.getFirst().size() - 2);
        double down = row - above;
        double right = column - left;
        double upper = heights.get(above).get(left) * (1 - right) + heights.get(above).get(left + 1) * right;
        double lower = heights.get(above + 1).get(left) * (1 - right) + heights.get(above + 1).get(left + 1) * right;
        return new Length(upper * (1 - down) + lower * down, Length.Unit.m);
    }

    /// The area for which there are heights.
    public GeoBounds bounds() {
        return new GeoBounds(north - step * (heights.size() - 1), west, north, west + step * (heights.getFirst().size() - 1));
    }

    /// Reads fields from a file in the folder src/main/resources of your project. Every field begins with a line with the word
    /// field, the time, the latitude and the longitude of its north west corner, and the step in degrees. Then a line for each
    /// row, with heights in meters.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<PressureField> fromResource(String file) {
        List<PressureField> fields = new ArrayList<>();
        String[] start = null;
        List<List<Double>> rows = new ArrayList<>();
        for (String[] line : Resources.parts(file)) {
            if (line[0].equals("field")) {
                add(fields, start, rows);
                start = line;
                rows = new ArrayList<>();
            } else {
                List<Double> row = new ArrayList<>();
                for (double height : Resources.numbers(line, 0)) {
                    row.add(height);
                }
                rows.add(List.copyOf(row));
            }
        }
        add(fields, start, rows);
        return List.copyOf(fields);
    }

    private static void add(List<PressureField> fields, String[] start, List<List<Double>> rows) {
        if (start != null) {
            fields.add(new PressureField(LocalDateTime.parse(start[1]), Double.parseDouble(start[2]),
                    Double.parseDouble(start[3]), Double.parseDouble(start[4]), List.copyOf(rows)));
        }
    }
}
