package jquanta.climate.exercises.level2;

import jquanta.climate.Resources;
import jquanta.climate.coast.SeaLevel;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/**
 * Exercise: When is it high tide tomorrow?
 *
 * The assignment is in exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.md. Every method
 * below that says TODO is yours to finish.
 */
public class HighTideTomorrow {

    /** The sea at Vlissingen, every ten minutes in December 2023. */
    static final List<SeaLevel> DECEMBER =
            SeaLevel.fromResource("/data/netherlands/rijkswaterstaat/sea_vlissingen_december_2023.csv");
    /** The same place, every hour around the flood of 1 February 1953. */
    static final List<SeaLevel> FLOOD =
            SeaLevel.fromResource("/data/netherlands/rijkswaterstaat/sea_vlissingen_february_1953.csv");
    /** All high tides of 2026, as Rijkswaterstaat calculated them. */
    static final List<LocalDateTime> EXPERTS =
            Resources.parts("/data/netherlands/rijkswaterstaat/high_tides_vlissingen_2026.csv", 2).stream()
                    .map(parts -> LocalDateTime.parse(parts[0])).toList();

    /** Hours from one high tide to the next, if there was only the Moon. */
    static final double MOON = 12.4206;
    /** And if there was only the Sun: half a day. */
    static final double SUN = 12;

    static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH);

    /** The waves count their hours from here. */
    static final LocalDateTime START = LocalDateTime.of(2023, 12, 1, 0, 0);
    /** Learn from the heights before this moment, and test with the others. */
    static final LocalDateTime END_OF_LEARNING = LocalDateTime.of(2023, 12, 15, 18, 30);

    static final List<SeaLevel> LEARN = DECEMBER.stream().filter(level -> level.time().isBefore(END_OF_LEARNING)).toList();
    static final List<SeaLevel> TEST = DECEMBER.stream().filter(level -> !level.time().isBefore(END_OF_LEARNING)).toList();

    public static void main(String[] args) {
        seaChart("The first three days", 1, 4).show();

        // Your program starts here
    }

    /** One wave of the tide, such as the one of the Moon. It goes up and down once in this many hours. */
    record Wave(double hours, double cosine, double sine) {

        /** How high the top is, in centimeters above the middle. */
        double height() {
            return Math.hypot(cosine, sine);
        }

        /** How much this wave adds to the sea at this time, in centimeters. */
        double at(LocalDateTime time) {
            double angle = angle(time, hours);
            return cosine * Math.cos(angle) + sine * Math.sin(angle);
        }
    }

    /** How far a wave of this many hours has turned at this time. A full turn is 2 pi. */
    static double angle(LocalDateTime time, double hours) {
        return 2 * Math.PI * hoursBetween(START, time) / hours;
    }

    static double hoursBetween(LocalDateTime from, LocalDateTime to) {
        return ChronoUnit.MINUTES.between(from, to) / 60.0;
    }

    static double cm(Length length) {
        return length.getInUnit(Length.Unit.cm);
    }

    /** Step 1: the moments that are higher than this many neighbors on both sides. */
    static List<SeaLevel> highTides(List<SeaLevel> levels, int neighbors) {
        // TODO
        return null;
    }

    /** Step 2: the hours from one high tide to the next, on average. */
    static double averageHours(List<SeaLevel> highs) {
        // TODO
        return 0;
    }

    /**
     * Step 2: how many minutes is the forecast wrong for the high tide that comes this many high tides later, on average?
     * This one is ready for you.
     */
    static double minutesWrong(List<SeaLevel> highs, int later) {
        double sum = 0;
        for (int i = later; i < highs.size(); i++) {
            sum += minutesWrong(highs.get(i - later), highs.get(i), later);
        }
        return sum / (highs.size() - later);
    }

    private static double minutesWrong(SeaLevel now, SeaLevel then, int later) {
        return Math.abs(hoursBetween(now.time(), then.time()) - later * MOON) * 60;
    }

    /** Step 3: the average height of the sea, in centimeters. */
    static double average(List<SeaLevel> levels) {
        // TODO
        return 0;
    }

    /** Step 3: which wave of this many hours is hidden in the heights? */
    static Wave findWave(List<SeaLevel> levels, double hours) {
        // TODO
        return null;
    }

    /** Step 3: the height of the sea at this time, in centimeters: the average, and all waves on top of it. */
    static double predict(double average, List<Wave> waves, LocalDateTime time) {
        // TODO
        return 0;
    }

    /** Step 3: how many centimeters is this forecast wrong, on average? */
    static double averageMiss(List<SeaLevel> levels, ToDoubleFunction<SeaLevel> forecast) {
        // TODO
        return 0;
    }

    /** Step 5: the high tides on this day: the moments that are higher than ten minutes earlier, and than ten minutes later. */
    static List<LocalDateTime> highTidesOn(LocalDate day, double average, List<Wave> waves) {
        // TODO
        return null;
    }

    /** Step 5: how many minutes are these waves wrong, on average, if the experts are right? This one is ready for you. */
    static double minutesWrong(List<LocalDateTime> experts, double average, List<Wave> waves) {
        double sum = 0;
        for (LocalDateTime expert : experts) {
            long closest = Long.MAX_VALUE;
            for (int days = -1; days <= 1; days++) {
                for (LocalDateTime ours : highTidesOn(expert.toLocalDate().plusDays(days), average, waves)) {
                    closest = Math.min(closest, Duration.between(expert, ours).abs().toMinutes());
                }
            }
            sum += closest;
        }
        return sum / experts.size();
    }

    /** Step 6: how much higher the sea is than the tide of the experts. */
    static Length surge(SeaLevel level) {
        // TODO
        return null;
    }

    /** Step 6: the moment with the highest number. */
    static SeaLevel highest(List<SeaLevel> levels, ToDoubleFunction<SeaLevel> number) {
        // TODO
        return null;
    }

    /** Step 1: the measured sea, from the beginning of one day of December to the beginning of another. This one is ready. */
    static SimpleChart seaChart(String title, int from, int to) {
        SimpleChart chart = newChart(title, "Day of December 2023");
        for (SeaLevel level : DECEMBER) {
            if (day(level) >= from && day(level) <= to) {
                chart.addPoint("Measured", day(level), cm(level.measured()));
            }
        }
        return chart;
    }

    /** Step 3: the same chart, with the waves that you found. This one is ready for you. */
    static SimpleChart waveChart(String title, int from, int to, double average, List<Wave> waves) {
        SimpleChart chart = seaChart(title, from, to);
        for (SeaLevel level : DECEMBER) {
            if (day(level) >= from && day(level) <= to) {
                chart.addPoint("Your waves", day(level), predict(average, waves, level.time()));
            }
        }
        return chart;
    }

    /** Step 4: only the high tides of the month, measured and in your waves. This one is ready for you. */
    static SimpleChart highTideChart(List<SeaLevel> highs, double average, Wave moon, Wave sun) {
        SimpleChart chart = newChart("How high is every high tide?", "Day of December 2023");
        for (SeaLevel high : highs) {
            chart.addPoint("Measured", day(high), cm(high.measured()));
            chart.addPoint("Only the Moon", day(high), predict(average, List.of(moon), high.time()));
            chart.addPoint("The Moon and the Sun", day(high), predict(average, List.of(moon, sun), high.time()));
        }
        return chart;
    }

    /** Step 6: the sea, the tide and the surge in the 48 hours from this day on. This one is ready. */
    static SimpleChart surgeChart(String title, List<SeaLevel> levels, LocalDate from) {
        SimpleChart chart = newChart(title, "Hours after midnight, when " + from.format(DAY) + " began");
        for (SeaLevel level : levels) {
            double hours = hoursBetween(from.atStartOfDay(), level.time());
            if (hours >= 0 && hours <= 48) {
                chart.addPoint("Measured", hours, cm(level.measured()));
                chart.addPoint("Tide", hours, cm(level.tide()));
                chart.addPoint("Surge", hours, cm(surge(level)));
            }
        }
        return chart;
    }

    private static SimpleChart newChart(String title, String time) {
        SimpleChart chart = new SimpleChart(title);
        chart.setXAxis(time);
        chart.setYAxis("Height of the sea (cm)");
        return chart;
    }

    /** Such as 21.5 for 21 December at noon. */
    private static double day(SeaLevel level) {
        return 1 + hoursBetween(START, level.time()) / 24;
    }

    /** Prints how wrong a forecast is, in the days that it has seen and in the other ones. This one is ready for you. */
    static void print(String name, ToDoubleFunction<SeaLevel> forecast) {
        System.out.printf("%s: %.0f cm wrong on the days to learn from, and %.0f on the days to test%n", name,
                averageMiss(LEARN, forecast), averageMiss(TEST, forecast));
    }

    static void print(String name, SeaLevel level) {
        System.out.printf("%s: %s, %.0f cm, the tide %.0f and the surge %.0f%n", name, clock(level.time()), cm(level.measured()),
                cm(level.tide()), cm(surge(level)));
    }

    /** Such as "21 December 21:50". */
    static String clock(LocalDateTime time) {
        return time.format(DAY) + time.format(DateTimeFormatter.ofPattern(" H:mm"));
    }
}
