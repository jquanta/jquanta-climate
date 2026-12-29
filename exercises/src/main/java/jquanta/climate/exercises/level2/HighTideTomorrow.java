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

/** Solution of the exercise in exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.md. */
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
        // Step 1
        seaChart("The first three days", 1, 4).show();
        for (int neighbors : List.of(1, 6, 18)) {
            System.out.println(neighbors + " neighbors: " + highTides(DECEMBER, neighbors).size() + " high tides");
        }
        List<SeaLevel> highs = highTides(DECEMBER, 18);
        List<SeaLevel> wrong = new ArrayList<>(highTides(DECEMBER, 1));
        wrong.removeAll(highs);
        wrong.forEach(level -> print("Not a high tide", level));

        // Step 2
        System.out.printf("%.2f hours between two high tides%n", averageHours(highs));
        System.out.printf("Tomorrow: %.0f minutes wrong on average, and %.0f at most%n", minutesWrong(highs, 2),
                mostMinutesWrong(highs, 2));
        System.out.printf("In a week: %.0f minutes wrong on average, and %.0f at most%n", minutesWrong(highs, 14),
                mostMinutesWrong(highs, 14));

        // Step 3
        double average = average(LEARN);
        Wave moon = findWave(LEARN, MOON);
        System.out.printf("Average %.0f cm, the wave of the Moon %.0f cm%n", average, moon.height());
        waveChart("Is there a wave of the Moon in the sea?", 1, 4, average, List.of(moon)).show();
        print("Only the Moon", level -> predict(average, List.of(moon), level.time()));

        // Step 4
        Wave sun = findWave(LEARN, SUN);
        System.out.printf("The wave of the Sun %.0f cm%n", sun.height());
        List<Wave> both = List.of(moon, sun);
        print("The Moon and the Sun", level -> predict(average, both, level.time()));
        print("The experts", level -> cm(level.tide()));
        highTideChart(highs, average, moon, sun).show();

        // Step 5
        for (LocalDate day : List.of(LocalDate.of(2023, 12, 25), LocalDate.of(2026, 12, 30))) {
            System.out.println("High tide on " + day + ": " + highTidesOn(day, average, both));
        }
        System.out.printf("In 2026: %.0f minutes wrong on average%n", minutesWrong(EXPERTS, average, both));

        // Step 6
        print("Highest sea", highest(DECEMBER, level -> cm(level.measured())));
        print("Highest surge", highest(DECEMBER, level -> cm(surge(level))));
        surgeChart("What did the storm of 21 December do?", DECEMBER, LocalDate.of(2023, 12, 21)).show();
        print("Highest sea in the flood", highest(FLOOD, level -> cm(level.measured())));
        print("Highest surge in the flood", highest(FLOOD, level -> cm(surge(level))));
        System.out.printf("If both came together: %.0f cm%n", worstCase(FLOOD));
        surgeChart("The flood of 1953", FLOOD, LocalDate.of(1953, 1, 31)).show();

        // Extra challenges
        List<Wave> four = List.of(moon, sun, findWave(LEARN, MOON / 2), findWave(LEARN, 12.6583));
        print("With a wave of 6.21 hours", level -> predict(average, four.subList(0, 3), level.time()));
        print("And with one of 12.66 hours", level -> predict(average, four, level.time()));
        System.out.printf("With one height per hour, a high tide is %.1f cm lower on average, and %.0f at most%n",
                hourlyLoss(false), hourlyLoss(true));
        System.out.printf("Only the Moon in 2026: %.0f minutes wrong%n", minutesWrong(EXPERTS, average, List.of(moon)));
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
        List<SeaLevel> highs = new ArrayList<>();
        for (int i = neighbors; i < levels.size() - neighbors; i++) {
            if (isHighest(levels, i, neighbors)) {
                highs.add(levels.get(i));
            }
        }
        return highs;
    }

    /** If the sea stays at the top for a while, the first moment counts. */
    private static boolean isHighest(List<SeaLevel> levels, int i, int neighbors) {
        double height = levels.get(i).measured().si;
        for (int away = 1; away <= neighbors; away++) {
            if (levels.get(i - away).measured().si >= height || levels.get(i + away).measured().si > height) {
                return false;
            }
        }
        return true;
    }

    /** Step 2: the hours from one high tide to the next, on average. */
    static double averageHours(List<SeaLevel> highs) {
        return hoursBetween(highs.getFirst().time(), highs.getLast().time()) / (highs.size() - 1);
    }

    /** Step 2: how many minutes is the forecast wrong for the high tide that comes this many high tides later, on average? */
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

    static double mostMinutesWrong(List<SeaLevel> highs, int later) {
        double most = 0;
        for (int i = later; i < highs.size(); i++) {
            most = Math.max(most, minutesWrong(highs.get(i - later), highs.get(i), later));
        }
        return most;
    }

    /** Step 3: the average height of the sea, in centimeters. */
    static double average(List<SeaLevel> levels) {
        double sum = 0;
        for (SeaLevel level : levels) {
            sum += cm(level.measured());
        }
        return sum / levels.size();
    }

    /** Step 3: which wave of this many hours is hidden in the heights? */
    static Wave findWave(List<SeaLevel> levels, double hours) {
        double average = average(levels);
        double cosine = 0;
        double sine = 0;
        for (SeaLevel level : levels) {
            double above = cm(level.measured()) - average;
            cosine += above * Math.cos(angle(level.time(), hours));
            sine += above * Math.sin(angle(level.time(), hours));
        }
        return new Wave(hours, 2 * cosine / levels.size(), 2 * sine / levels.size());
    }

    /** Step 3: the height of the sea at this time, in centimeters: the average, and all waves on top of it. */
    static double predict(double average, List<Wave> waves, LocalDateTime time) {
        double height = average;
        for (Wave wave : waves) {
            height += wave.at(time);
        }
        return height;
    }

    /** Step 3: how many centimeters is this forecast wrong, on average? */
    static double averageMiss(List<SeaLevel> levels, ToDoubleFunction<SeaLevel> forecast) {
        double sum = 0;
        for (SeaLevel level : levels) {
            sum += Math.abs(cm(level.measured()) - forecast.applyAsDouble(level));
        }
        return sum / levels.size();
    }

    /** Step 5: the high tides on this day: the moments that are higher than ten minutes earlier, and than ten minutes later. */
    static List<LocalDateTime> highTidesOn(LocalDate day, double average, List<Wave> waves) {
        List<LocalDateTime> highs = new ArrayList<>();
        for (int minute = 0; minute < 24 * 60; minute += 10) {
            LocalDateTime time = day.atStartOfDay().plusMinutes(minute);
            double height = predict(average, waves, time);
            if (height > predict(average, waves, time.minusMinutes(10))
                    && height >= predict(average, waves, time.plusMinutes(10))) {
                highs.add(time);
            }
        }
        return highs;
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
        return level.measured().subtract(level.tide());
    }

    /** Step 6: the moment with the highest number. */
    static SeaLevel highest(List<SeaLevel> levels, ToDoubleFunction<SeaLevel> number) {
        SeaLevel highest = levels.getFirst();
        for (SeaLevel level : levels) {
            if (number.applyAsDouble(level) > number.applyAsDouble(highest)) {
                highest = level;
            }
        }
        return highest;
    }

    /** Step 6: the highest surge on top of the tide at the moment when the sea was the highest, in centimeters. */
    static double worstCase(List<SeaLevel> levels) {
        SeaLevel strongest = highest(levels, level -> cm(surge(level)));
        SeaLevel top = highest(levels, level -> cm(level.measured()));
        return cm(surge(strongest)) + cm(top.tide());
    }

    /** Extra challenge: how much of a high tide do you miss with one height per hour, always 40 minutes after the hour? */
    static double hourlyLoss(boolean most) {
        double sum = 0;
        double largest = 0;
        List<SeaLevel> highs = highTides(DECEMBER, 18);
        for (SeaLevel high : highs) {
            double best = DECEMBER.stream().filter(level -> level.time().getMinute() == 40)
                    .filter(level -> Math.abs(hoursBetween(high.time(), level.time())) < 2)
                    .mapToDouble(level -> cm(level.measured())).max().orElseThrow();
            sum += cm(high.measured()) - best;
            largest = Math.max(largest, cm(high.measured()) - best);
        }
        return most ? largest : sum / highs.size();
    }

    /** Step 1: the measured sea, from the beginning of one day of December to the beginning of another. */
    static SimpleChart seaChart(String title, int from, int to) {
        SimpleChart chart = newChart(title, "Day of December 2023");
        for (SeaLevel level : DECEMBER) {
            if (day(level) >= from && day(level) <= to) {
                chart.addPoint("Measured", day(level), cm(level.measured()));
            }
        }
        return chart;
    }

    /** Step 3: the same chart, with the waves that you found. */
    static SimpleChart waveChart(String title, int from, int to, double average, List<Wave> waves) {
        SimpleChart chart = seaChart(title, from, to);
        for (SeaLevel level : DECEMBER) {
            if (day(level) >= from && day(level) <= to) {
                chart.addPoint("Your waves", day(level), predict(average, waves, level.time()));
            }
        }
        return chart;
    }

    /** Step 4: only the high tides of the month, measured and in your waves. */
    static SimpleChart highTideChart(List<SeaLevel> highs, double average, Wave moon, Wave sun) {
        SimpleChart chart = newChart("How high is every high tide?", "Day of December 2023");
        for (SeaLevel high : highs) {
            chart.addPoint("Measured", day(high), cm(high.measured()));
            chart.addPoint("Only the Moon", day(high), predict(average, List.of(moon), high.time()));
            chart.addPoint("The Moon and the Sun", day(high), predict(average, List.of(moon, sun), high.time()));
        }
        return chart;
    }

    /** Step 6: the sea, the tide and the surge in the 48 hours from this day on. */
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

    /** Prints how wrong a forecast is, in the days that it has seen and in the other ones. */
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
