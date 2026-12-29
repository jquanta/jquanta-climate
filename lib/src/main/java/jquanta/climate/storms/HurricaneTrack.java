package jquanta.climate.storms;

import jquanta.climate.Resources;
import jquanta.common.maps.GeoCorridor;
import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Speed;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/// The road of one tropical storm or hurricane: where its center was, every six hours.
///
/// ```
/// List<HurricaneTrack> all = HurricaneTrack.fromResource("/data/atlantic/hurdat2/hurricanes.csv");
/// HurricaneTrack katrina = HurricaneTrack.find(all, "Katrina", 2005);
/// ```
///
/// @param name  such as "Katrina", or "Unnamed". A name can come back after some years
/// @param year  the year of the season
/// @param fixes every six hours, from the first one to the last one
public record HurricaneTrack(String name, int year, List<Fix> fixes) {

    /// The time between two fixes, in hours.
    public static final int STEP = 6;

    /// One moment.
    ///
    /// @param time     in UTC, the time in Greenwich
    /// @param place    the center of the storm
    /// @param wind     the strongest wind of the storm, as an average of one minute
    /// @param tropical true if it is a tropical storm or a hurricane at this moment. Before that, it is still too weak, and
    ///                 after that, it often becomes an ordinary storm
    public record Fix(LocalDateTime time, GeoPlace place, Speed wind, boolean tropical) {
    }

    /// Nobody can change the list afterwards.
    public HurricaneTrack {
        fixes = List.copyOf(fixes);
    }

    /// The fix at exactly this time, or nothing if the storm wasn't there then, or if it is not at 0, 6, 12 or 18 o'clock.
    public Optional<Fix> at(LocalDateTime time) {
        long hours = Duration.between(fixes.getFirst().time(), time).toHours();
        int index = (int) (hours / STEP);
        boolean found = hours >= 0 && index < fixes.size() && fixes.get(index).time().equals(time);
        return found ? Optional.of(fixes.get(index)) : Optional.empty();
    }

    /// The road between two moments, as a line for on a map.
    public GeoCorridor road(LocalDateTime from, LocalDateTime to) {
        return new GeoCorridor(fixes.stream().filter(fix -> !fix.time().isBefore(from) && !fix.time().isAfter(to))
                .map(Fix::place).toList());
    }

    /// The storm with this name in this year.
    ///
    /// @throws IllegalArgumentException if it is not in the list
    public static HurricaneTrack find(List<HurricaneTrack> tracks, String name, int year) {
        return tracks.stream().filter(track -> track.year == year && track.name.equalsIgnoreCase(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("There is no " + name + " in " + year + "."));
    }

    /// Reads storms from a file in the folder src/main/resources of your project. For each storm, there is a line with the word
    /// storm, its name, its year and the time of its first fix. Then a line for every six hours: the latitude, the longitude,
    /// the wind in knots, and a t when it is a tropical storm or a hurricane.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<HurricaneTrack> fromResource(String file) {
        List<HurricaneTrack> tracks = new ArrayList<>();
        String[] storm = null;
        List<Fix> fixes = new ArrayList<>();
        for (String[] line : Resources.parts(file)) {
            if (line[0].equals("storm")) {
                add(tracks, storm, fixes);
                storm = line;
                fixes = new ArrayList<>();
            } else {
                LocalDateTime time = LocalDateTime.parse(storm[3]).plusHours((long) STEP * fixes.size());
                fixes.add(new Fix(time, new GeoPlace(Double.parseDouble(line[0]), Double.parseDouble(line[1])),
                        new Speed(Double.parseDouble(line[2]), Speed.Unit.kt), line.length > 3));
            }
        }
        add(tracks, storm, fixes);
        return List.copyOf(tracks);
    }

    private static void add(List<HurricaneTrack> tracks, String[] storm, List<Fix> fixes) {
        if (storm != null) {
            tracks.add(new HurricaneTrack(storm[1], Integer.parseInt(storm[2]), fixes));
        }
    }
}
