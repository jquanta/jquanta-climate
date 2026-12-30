package jquanta.climate.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.common.charts.Slider;
import jquanta.common.maps.ColorScale;
import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.climate.water.ElevationGrid;
import jquanta.climate.water.ElevationGrid.Square;
import org.djunits.quantity.*;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/** Solution of the exercise in exercises/docs/level-2/2_below_the_storm/below_the_storm.md. */
public class BelowTheStorm {

    /** The whole country in squares of 500 by 500 meters, without its dikes. */
    static final ElevationGrid COUNTRY = ElevationGrid.fromResources(new DutchGrid(10_000, 618_500),
            "/data/netherlands/ahn/heights.txt", "/data/netherlands/cbs/people.txt");

    /** The sea on a normal day. */
    static final Length TODAY = meters(0);
    /** The sea at Vlissingen in the night of 1 February 1953. */
    static final Length STORM = meters(4.55);

    static final ColorScale DEPTH = ColorScale.water(0, 8, "m");

    public static void main(String[] args) {
        // Step 1 and 2
        heightMap().show();
        print("Below the sea today", below(TODAY));
        print("Below the sea, 1 meter higher", below(meters(1)));
        depthMap("Below the sea today", below(TODAY), TODAY).show();

        // Step 3
        print("Reached today", flooded(TODAY));
        print("Reached, 1 meter higher", flooded(meters(1)));
        Set<Square> lowAndDry = below(TODAY);
        lowAndDry.removeAll(flooded(TODAY));
        print("Low, but dry today", lowAndDry);
        depthMap("Low, but dry", lowAndDry, TODAY).show();

        // Step 4
        floodMap().show();
        areaChart().show();

        // Step 5
        print("The storm of 1953", flooded(STORM));

        // Extra challenges
        print("Low tide, 1 meter lower", flooded(meters(-1)));
        print("All ice melted", flooded(meters(70)));
        for (String town : new String[]{"Rotterdam", "Amsterdam", "Utrecht", "Groningen", "Maastricht"}) {
            System.out.println(town + ": " + floodHeight(place(town)));
        }
        Set<Square> coast = dike(COAST);
        print("The storm, with the Afsluitdijk", flooded(STORM, dike(AFSLUITDIJK)));
        print("The storm, with a dike of " + coast.size() + " squares along the whole coast", flooded(STORM, coast));
        coast.removeAll(dike(HOLE));
        print("The storm, with a hole in that dike", flooded(STORM, coast));
    }

    static Length meters(double height) {
        return new Length(height, Length.Unit.m);
    }

    /** Step 1: how high is the land? */
    static SimpleMap heightMap() {
        SimpleMap map = new SimpleMap("How high is the Netherlands?");
        map.addGrid("Meters above the sea", COUNTRY.grid(square -> COUNTRY.height(square).si), ColorScale.of(-5, 20, "m"));
        map.addSource("Heights: AHN", "https://www.ahn.nl");
        return map;
    }

    /** Step 1: all squares of land that are lower than the sea. */
    static Set<Square> below(Length sea) {
        Set<Square> low = new HashSet<>();
        for (Square square : COUNTRY.land()) {
            if (COUNTRY.height(square).si < sea.si) {
                low.add(square);
            }
        }
        return low;
    }

    /** Step 1: which part of all land is this, in percent? */
    static double percentOfLand(Set<Square> squares) {
        return 100 * COUNTRY.area(squares).si / COUNTRY.area(COUNTRY.land()).si;
    }

    /** Step 3: can the water stand in this square? */
    static boolean canBeWet(Square square, Length sea) {
        return COUNTRY.isWater(square) || COUNTRY.height(square).si < sea.si;
    }

    /** Step 3: all squares that the water reaches from the open sea. */
    static Set<Square> flooded(Length sea) {
        return flooded(sea, Set.of());
    }

    /** Step 3, with the last extra challenge: the same, but the squares of a dike are always dry. */
    static Set<Square> flooded(Length sea, Set<Square> dike) {
        Set<Square> wet = new HashSet<>();
        Queue<Square> waiting = new ArrayDeque<>();
        wet.add(COUNTRY.openSea());
        waiting.add(COUNTRY.openSea());
        while (!waiting.isEmpty()) {
            for (Square next : COUNTRY.neighbors(waiting.remove())) {
                if (!dike.contains(next) && canBeWet(next, sea) && wet.add(next)) {
                    waiting.add(next);
                }
            }
        }
        return wet;
    }

    /** A map of these squares, with how deep they are below the sea. */
    static SimpleMap depthMap(String title, Set<Square> squares, Length sea) {
        SimpleMap map = new SimpleMap(title);
        map.addGrid("Meters below the sea", depths(squares, sea), DEPTH);
        map.addSource("Heights: AHN", "https://www.ahn.nl");
        return map;
    }

    /** For every square in the set, how deep it is below the sea. The other squares have no color. */
    static GeoGrid depths(Set<Square> squares, Length sea) {
        return COUNTRY.grid(square -> squares.contains(square) ? sea.si - COUNTRY.height(square).si : Double.NaN);
    }

    /** Step 4: a map with a slider for the height of the sea. */
    static SimpleMap floodMap() {
        SimpleMap map = new SimpleMap("A country without dikes");
        Slider slider = map.addSlider("The sea", -2, 8, 0, "m");
        map.addGrid("Depth of the water", () -> {
            Length sea = meters(slider.value());
            return depths(flooded(sea), sea);
        }, DEPTH);
        map.addInfo("Under water", () -> percent(flooded(meters(slider.value()))) + " of the land");
        map.addSource("Heights: AHN", "https://www.ahn.nl");
        return map;
    }

    /** Step 4: how much land is under water, for every height of the sea? */
    static SimpleChart areaChart() {
        SimpleChart chart = new SimpleChart("How much land does the sea take?");
        chart.setXAxis("Height of the sea (m)");
        chart.setYAxis("Part of the land (%)");
        for (double height = -7; height <= 20; height += 0.5) {
            chart.addPoint("Lower than the sea", height, percentOfLand(below(meters(height))));
            chart.addPoint("Reached by the sea", height, percentOfLand(flooded(meters(height))));
        }
        return chart;
    }

    /**
     * Extra challenge: the lowest sea, in steps of 10 centimeters, that reaches this place. Every try cuts the part that is
     * left in half, so 12 tries are enough.
     */
    static Length floodHeight(GeoPlace place) {
        Square square = COUNTRY.squareAt(place);
        // In decimeters: always dry, and always wet
        int dry = -70;
        int wet = 3_000;
        while (wet - dry > 1) {
            int middle = (dry + wet) / 2;
            if (flooded(meters(middle / 10.0)).contains(square)) {
                wet = middle;
            } else {
                dry = middle;
            }
        }
        return meters(wet / 10.0);
    }

    /** The middle of five towns. */
    static GeoPlace place(String town) {
        return switch (town) {
            case "Rotterdam" -> new GeoPlace(51.9225, 4.4792);
            case "Amsterdam" -> new GeoPlace(52.3731, 4.8926);
            case "Utrecht" -> new GeoPlace(52.0907, 5.1214);
            case "Groningen" -> new GeoPlace(53.2194, 6.5665);
            case "Maastricht" -> new GeoPlace(50.8492, 5.6884);
            default -> throw new IllegalArgumentException("Look up where " + town + " is.");
        };
    }

    private static void print(String name, Set<Square> squares) {
        System.out.printf("%s: %s, %.0f km², %,d people%n", name, percent(squares),
                COUNTRY.area(squares).getInUnit(Area.Unit.km2), COUNTRY.people(squares));
    }

    /** Such as "54.0%" of all land. */
    static String percent(Set<Square> squares) {
        return String.format("%.1f%%", percentOfLand(squares));
    }

    /** The dam between Noord-Holland and Friesland, from one end to the other. */
    static final List<GeoPlace> AFSLUITDIJK = List.of(new GeoPlace(52.930, 5.035), new GeoPlace(53.075, 5.335));

    /** A dike through the sea, from Belgium to Germany, around the whole coast and all islands. */
    static final List<GeoPlace> COAST = List.of(new GeoPlace(51.36, 3.35), new GeoPlace(51.53, 3.40), new GeoPlace(51.72, 3.62),
            new GeoPlace(51.85, 3.83), new GeoPlace(51.99, 3.95), new GeoPlace(52.10, 4.22), new GeoPlace(52.47, 4.52),
            new GeoPlace(52.97, 4.68), new GeoPlace(53.18, 4.80), new GeoPlace(53.32, 5.05), new GeoPlace(53.48, 5.70),
            new GeoPlace(53.52, 6.40), new GeoPlace(53.53, 6.65), new GeoPlace(53.35, 7.00), new GeoPlace(53.22, 7.23));

    /** Two kilometers of that dike, in front of the harbor of Rotterdam. */
    static final List<GeoPlace> HOLE = List.of(new GeoPlace(51.990, 3.950), new GeoPlace(52.001, 3.977));

    /** Extra challenge: all squares on the straight lines between these places. */
    static Set<Square> dike(List<GeoPlace> places) {
        Set<Square> squares = new HashSet<>();
        for (int i = 1; i < places.size(); i++) {
            GeoPlace from = places.get(i - 1);
            GeoPlace to = places.get(i);
            // Steps that are so small that you never jump over a square
            for (double part = 0; part <= 1; part += 0.001) {
                squares.add(COUNTRY.squareAt(new GeoPlace(from.latitude() + part * (to.latitude() - from.latitude()),
                        from.longitude() + part * (to.longitude() - from.longitude()))));
            }
        }
        return squares;
    }
}
