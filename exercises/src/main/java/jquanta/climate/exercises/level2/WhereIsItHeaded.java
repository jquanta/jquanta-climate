package jquanta.climate.exercises.level2;

import jquanta.climate.storms.Coriolis;
import jquanta.climate.storms.HurricaneTrack;
import jquanta.climate.storms.HurricaneTrack.Fix;
import jquanta.climate.storms.PressureField;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import org.djunits.quantity.*;

import java.awt.Color;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Solution of the exercise in exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md. */
public class WhereIsItHeaded {

    /** All storms of the Atlantic Ocean since 1950. */
    static final List<HurricaneTrack> STORMS = HurricaneTrack.fromResource("/data/atlantic/hurdat2/hurricanes.csv");
    /** The pressure high in the air around 15 hurricanes, every six hours. */
    static final Map<LocalDateTime, List<PressureField>> FIELDS = fields();
    static final HurricaneTrack KATRINA = HurricaneTrack.find(STORMS, "Katrina", 2005);
    /** Friday 26 August 2005, two o'clock in the afternoon in Florida. */
    static final LocalDateTime FRIDAY = LocalDateTime.of(2005, 8, 26, 18, 0);

    /** Gravity, in m/s². */
    static final double GRAVITY = 9.81;
    /** How far from the center you look at the pressure. Closer by, you see mostly the hurricane itself. */
    static final Length FAR = new Length(700, Length.Unit.km);
    static final Length NEAR_IN_HISTORY = new Length(300, Length.Unit.km);
    static final Duration DAY = new Duration(24, Duration.Unit.h);

    /** A storm at one moment, 12 hours before it, and a day after it. The last one is only to check a forecast. */
    record Moment(HurricaneTrack storm, Fix before, Fix now, Fix tomorrow) {

        Movement last12Hours() {
            return Movement.between(before.place(), now.place());
        }

        Movement nextDay() {
            return Movement.between(now.place(), tomorrow.place());
        }
    }

    /** How far something goes to the north and to the east. A distance below zero is to the south or the west. */
    record Movement(Length north, Length east) {

        static Movement between(GeoPlace from, GeoPlace to) {
            double middle = Math.toRadians((from.latitude() + to.latitude()) / 2);
            return new Movement(DEGREE.scaleBy(to.latitude() - from.latitude()),
                    DEGREE.scaleBy((to.longitude() - from.longitude()) * Math.cos(middle)));
        }

        Movement times(double factor) {
            return new Movement(north.scaleBy(factor), east.scaleBy(factor));
        }

        Movement plus(Movement other) {
            return new Movement(north.add(other.north), east.add(other.east));
        }

        Length length() {
            return new Length(Math.hypot(north.si, east.si), Length.Unit.m);
        }

        /** The angle between two directions, in degrees: from 0 to 180. */
        double angleTo(Movement other) {
            double same = north.si * other.north.si + east.si * other.east.si;
            double across = north.si * other.east.si - east.si * other.north.si;
            return Math.abs(Math.toDegrees(Math.atan2(across, same)));
        }

        GeoPlace from(GeoPlace start) {
            double latitude = start.latitude() + north.si / DEGREE.si;
            double middle = Math.toRadians((start.latitude() + latitude) / 2);
            return new GeoPlace(latitude, start.longitude() + east.si / DEGREE.si / Math.cos(middle));
        }
    }

    /** One degree of latitude. */
    static final Length DEGREE = new Length(111.195, Length.Unit.km);

    /** A way to say where a storm will be tomorrow. */
    interface Forecast {
        GeoPlace tomorrow(Moment moment);
    }

    static final Map<String, Forecast> FORECASTS = new LinkedHashMap<>();

    static {
        FORECASTS.put("It stays where it is", moment -> moment.now().place());
        FORECASTS.put("Straight on", WhereIsItHeaded::straightOn);
        FORECASTS.put("As in history", WhereIsItHeaded::asInHistory);
        FORECASTS.put("With the wind", WhereIsItHeaded::withTheWind);
        FORECASTS.put("The middle of the last three", WhereIsItHeaded::middle);
    }

    public static void main(String[] args) {
        // Step 1
        Moment friday = moment(KATRINA, FRIDAY);
        System.out.println(STORMS.size() + " storms. Friday: " + friday.now());
        System.out.printf("In 12 hours: %.0f km, so %.0f km an hour%n", km(friday.last12Hours().length()),
                km(friday.last12Hours().length()) / 12);
        report(friday);

        // Step 2
        System.out.println("In history: " + likeThis(friday).size() + " moments");
        // Step 3
        PressureField field = field(friday);
        for (double course : new double[] {0, 90, 180, 270}) {
            System.out.printf("%.0f degrees: %.0f m%n", course, field.heightAt(around(friday, course)).si);
        }
        Movement wind = wind(friday);
        System.out.printf("Wind: %.1f m/s to the north, %.1f m/s to the east%n", wind.north().si / DAY.si, wind.east().si / DAY.si);
        map(friday).show();

        // Step 4
        for (int days = 0; days <= 3; days++) {
            report(moment(KATRINA, FRIDAY.plusDays(days)));
        }

        // Step 5
        List<Moment> all = moments();
        System.out.println(all.size() + " moments");
        for (Map.Entry<String, Forecast> entry : FORECASTS.entrySet()) {
            System.out.printf("%s: on average %.0f km wrong%n", entry.getKey(), km(averageMistake(entry.getValue(), all)));
        }
        for (String name : List.of("Katrina", "Wilma", "Sandy", "Joaquin", "Harvey", "Irma", "Florence")) {
            List<Moment> own = all.stream().filter(moment -> moment.storm().name().equals(name)).toList();
            System.out.print(name + " (" + own.size() + ")");
            FORECASTS.values().forEach(forecast -> System.out.printf(", %.0f", km(averageMistake(forecast, own))));
            System.out.println();
        }

        // Step 6
        Length cone = cone(WhereIsItHeaded::middle, all);
        System.out.printf("Two out of three are within %.0f km%n", km(cone));
    }

    /** Step 1: it goes on in the same direction, with the same speed. */
    static GeoPlace straightOn(Moment moment) {
        return moment.last12Hours().times(2).from(moment.now().place());
    }

    /** Step 1: how far the forecast is from the real place. */
    static Length mistake(Forecast forecast, Moment moment) {
        return forecast.tomorrow(moment).distanceTo(moment.tomorrow().place());
    }

    /** Step 2: all older moments of storms that were close to here, and went in about the same direction. */
    static List<Moment> likeThis(Moment moment) {
        List<Moment> found = new ArrayList<>();
        for (Moment old : HISTORY) {
            if (old.storm().year() < moment.storm().year()
                    && old.now().place().distanceTo(moment.now().place()).lt(NEAR_IN_HISTORY)
                    && old.last12Hours().angleTo(moment.last12Hours()) < 45) {
                found.add(old);
            }
        }
        return found;
    }

    /** Step 2: it does what those storms did on average. */
    static GeoPlace asInHistory(Moment moment) {
        List<Moment> old = likeThis(moment);
        if (old.size() < 5) {
            return straightOn(moment);
        }
        Movement total = new Movement(Length.ZERO, Length.ZERO);
        for (Moment one : old) {
            total = total.plus(one.nextDay());
        }
        return total.times(1.0 / old.size()).from(moment.now().place());
    }

    /** Step 3: the place at this distance from the storm, on this compass course. Ready for you. */
    static GeoPlace around(Moment moment, double course) {
        return moment.now().place().destination(new Angle(course, Angle.Unit.deg), FAR);
    }

    /** Step 3: how far the air goes in a day, from the slope of the pressure around the storm. */
    static Movement wind(Moment moment) {
        PressureField field = field(moment);
        double toNorth = field.heightAt(around(moment, 0)).si - field.heightAt(around(moment, 180)).si;
        double toEast = field.heightAt(around(moment, 90)).si - field.heightAt(around(moment, 270)).si;
        double turning = Coriolis.parameter(moment.now().place().latitude());
        Speed north = new Speed(GRAVITY / turning * toEast / (2 * FAR.si), Speed.Unit.m_s);
        Speed east = new Speed(-GRAVITY / turning * toNorth / (2 * FAR.si), Speed.Unit.m_s);
        return new Movement(north.multiply(DAY), east.multiply(DAY));
    }

    /** Step 3: the air carries the storm along. */
    static GeoPlace withTheWind(Moment moment) {
        return wind(moment).from(moment.now().place());
    }

    /** Step 5: the middle of the three forecasts. */
    static GeoPlace middle(Moment moment) {
        GeoPlace now = moment.now().place();
        Movement total = Movement.between(now, straightOn(moment)).plus(Movement.between(now, asInHistory(moment)))
                .plus(Movement.between(now, withTheWind(moment)));
        return total.times(1.0 / 3).from(now);
    }

    /** Step 5: the average mistake of this forecast. */
    static Length averageMistake(Forecast forecast, List<Moment> moments) {
        Length total = Length.ZERO;
        for (Moment moment : moments) {
            total = total.add(mistake(forecast, moment));
        }
        return total.divideBy(moments.size());
    }

    /** Step 6: two out of three mistakes are smaller than this. */
    static Length cone(Forecast forecast, List<Moment> moments) {
        List<Length> mistakes = new ArrayList<>(moments.stream().map(moment -> mistake(forecast, moment)).toList());
        mistakes.sort(Comparator.naturalOrder());
        return mistakes.get(mistakes.size() * 2 / 3);
    }

    static void report(Moment moment) {
        System.out.print(moment.now().time());
        FORECASTS.forEach((name, forecast) -> System.out.printf(", %s: %.0f km", name, km(mistake(forecast, moment))));
        System.out.println();
    }

    /** Every moment of all storms at which it was a tropical storm or a hurricane. Ready for you. */
    static final List<Moment> HISTORY = STORMS.stream().flatMap(storm -> allMoments(storm).stream()).toList();

    /** The moments of the 15 hurricanes for which we have the pressure. Ready for you. */
    static List<Moment> moments() {
        return HISTORY.stream().filter(moment -> FIELDS.containsKey(moment.now().time()) && fieldOrNull(moment) != null).toList();
    }

    private static List<Moment> allMoments(HurricaneTrack storm) {
        List<Moment> moments = new ArrayList<>();
        List<Fix> fixes = storm.fixes();
        for (int i = 2; i < fixes.size() - 4; i++) {
            if (fixes.get(i).tropical()) {
                moments.add(new Moment(storm, fixes.get(i - 2), fixes.get(i), fixes.get(i + 4)));
            }
        }
        return moments;
    }

    static Moment moment(HurricaneTrack storm, LocalDateTime time) {
        return new Moment(storm, storm.at(time.minusHours(12)).orElseThrow(), storm.at(time).orElseThrow(),
                storm.at(time.plusHours(24)).orElseThrow());
    }

    /** The pressure around this storm at this moment. */
    static PressureField field(Moment moment) {
        PressureField field = fieldOrNull(moment);
        if (field == null) {
            throw new IllegalArgumentException("There is no pressure for " + moment.storm().name() + " at " + moment.now().time());
        }
        return field;
    }

    /** Two storms can live at the same time, so take the field with this storm in the middle. */
    private static PressureField fieldOrNull(Moment moment) {
        GeoPlace place = moment.now().place();
        for (PressureField field : FIELDS.getOrDefault(moment.now().time(), List.of())) {
            GeoBounds bounds = field.bounds();
            GeoPlace middle = new GeoPlace((bounds.north() + bounds.south()) / 2, (bounds.west() + bounds.east()) / 2);
            if (Math.abs(middle.latitude() - place.latitude()) < 1 && Math.abs(middle.longitude() - place.longitude()) < 1) {
                return field;
            }
        }
        return null;
    }

    private static Map<LocalDateTime, List<PressureField>> fields() {
        Map<LocalDateTime, List<PressureField>> fields = new LinkedHashMap<>();
        for (PressureField field : PressureField.fromResource("/data/atlantic/era5/heights.csv")) {
            fields.computeIfAbsent(field.time(), time -> new ArrayList<>()).add(field);
        }
        return fields;
    }

    static double km(Length length) {
        return length.getInUnit(Length.Unit.km);
    }

    private static final List<Color> COLORS = List.of(new Color(0x2B6CA3), new Color(0x6FA8CF), new Color(0xBBD9E8),
            new Color(0xF6E7B0), new Color(0xF2B75E), new Color(0xD9763A));

    /** The pressure as a landscape in colors, with the road of the storm. Ready for you. */
    static WorldMap map(Moment moment) {
        PressureField field = field(moment);
        WorldMap map = new WorldMap(moment.storm().name() + ", " + moment.now().time().toString().replace("T", ", ") + " UTC");
        GeoPlace now = moment.now().place();
        map.setView(new GeoBounds(now.latitude() - 5, now.longitude() - 8, now.latitude() + 8, now.longitude() + 8));
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/land.csv"));
        addHeights(map, field);
        map.addCorridor("Until now", moment.storm().road(moment.now().time().minusDays(3), moment.now().time()));
        FORECASTS.forEach((name, forecast) -> {
            GeoPlace tomorrow = forecast.tomorrow(moment);
            if (tomorrow != null && !name.startsWith("It stays") && !name.startsWith("The middle")) {
                map.addPlace(name, tomorrow);
            }
        });
        map.addPlace("Really", moment.tomorrow().place());
        map.addSource("Pressure: Copernicus ERA5", "https://cds.climate.copernicus.eu/datasets/reanalysis-era5-pressure-levels");
        map.addSource("Hurricanes: NOAA HURDAT2", "https://www.nhc.noaa.gov/data/");
        return map;
    }

    private static void addHeights(WorldMap map, PressureField field) {
        int lowest = 4380;
        int step = 20;
        for (int group = COLORS.size() - 1; group >= 0; group--) {
            String name = group == 0 ? "less than " + (lowest + step) + " m"
                    : group == COLORS.size() - 1 ? "more than " + (lowest + group * step) + " m"
                    : lowest + group * step + " to " + (lowest + (group + 1) * step) + " m";
            for (int row = 0; row < field.heights().size(); row++) {
                for (int column = 0; column < field.heights().get(row).size(); column++) {
                    double height = field.heights().get(row).get(column);
                    if (Math.clamp((int) Math.floor((height - lowest) / step), 0, COLORS.size() - 1) == group) {
                        double latitude = field.north() - row * field.step();
                        double longitude = field.west() + column * field.step();
                        double half = field.step() / 2;
                        map.addArea(name, GeoPolygon.of(new GeoPlace(latitude - half, longitude - half),
                                new GeoPlace(latitude - half, longitude + half), new GeoPlace(latitude + half, longitude + half),
                                new GeoPlace(latitude + half, longitude - half)), COLORS.get(group));
                    }
                }
            }
        }
    }
}
