package jquanta.climate.exercises.level3;

import jquanta.climate.balance.ClimateBox;
import jquanta.climate.balance.ClimateYear;
import jquanta.climate.balance.ClimateYear.Cause;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Solution of the exercise in exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md. */
public class WhyWarmer {

    /** Every year from 1750 to 2025: seven causes, and what people measured. */
    static final List<ClimateYear> YEARS = ClimateYear.fromResource("/data/world/igcc/years.csv");
    static final Duration ONE_YEAR = new Duration(365.25, Duration.Unit.day);

    /** What the Earth takes in from the Sun, on average over day and night: 340 watts, minus the 29.4% that is reflected. */
    static final double TAKES_IN = 1361.0 / 4 * (1 - 0.294);
    /** The Stefan-Boltzmann constant, in W/(m² K⁴). */
    static final double SIGMA = 5.670374419e-8;

    public static void main(String[] args) {
        // Step 1
        System.out.printf("Takes in %.0f W/m2. Without greenhouse gases %.1f °C. The ground at 15 °C radiates %.0f W/m2%n", TAKES_IN,
                celsius(balance(TAKES_IN)), radiates(new Temperature(15, Temperature.Unit.degC)));

        // Step 2
        for (double ppm : new double[] {278.4, 425.6, 556.8, 1113.6}) {
            System.out.printf("%.1f ppm: %.2f W/m2, in the end %.1f degrees%n", ppm, co2(ppm),
                    ClimateBox.AVERAGE.inTheEnd(co2(ppm)).si);
        }

        // Step 3
        for (ClimateYear year : YEARS) {
            if (List.of(1850, 1900, 1950, 2000, 2025).contains(year.year())) {
                System.out.printf("%d: %.0f ppm, all causes %.2f W/m2, of people %.2f%n", year.year(), year.co2(),
                        extra(year, ALL), extra(year, PEOPLE));
            }
        }
        System.out.println("2025: " + YEARS.getLast().causes());

        // Step 4 and 5
        report("All", ALL);
        report("People", PEOPLE);
        report("Nature", NATURE);
        report("Only the Sun", EnumSet.of(Cause.SUN));
        report("Only volcanoes", EnumSet.of(Cause.VOLCANOES));
        report("Only CO2", EnumSet.of(Cause.CO2));
        report("Without smoke", EnumSet.complementOf(EnumSet.of(Cause.SMOKE)));
        System.out.printf("Measured: %.2f%n", average(measured(), 2016, 2025));
        List<Double> all = warming(ALL);
        for (int year : new int[] {1883, 1885, 1991, 1992}) {
            System.out.printf("%d: %.2f, measured %.2f%n", year, all.get(year - 1750), measured().get(year - 1750));
        }
        chart().show();

        // Step 6
        double now = extra(YEARS.getLast(), PEOPLE);
        List<Double> stays = future(now, now);
        List<Double> goesOn = future(now, 6);
        List<Double> less = future(now, 2);
        for (int year : new int[] {2025, 2050, 2100}) {
            System.out.printf("%d: stays the same %.2f, goes on %.2f, less %.2f%n", year, stays.get(year - 1750),
                    goesOn.get(year - 1750), less.get(year - 1750));
        }
    }

    static final Set<Cause> ALL = EnumSet.allOf(Cause.class);
    static final Set<Cause> PEOPLE = causes(Cause::human);
    static final Set<Cause> NATURE = causes(cause -> !cause.human());

    private static Set<Cause> causes(Predicate<Cause> which) {
        Set<Cause> causes = EnumSet.noneOf(Cause.class);
        for (Cause cause : Cause.values()) {
            if (which.test(cause)) {
                causes.add(cause);
            }
        }
        return causes;
    }

    /** Step 1: what every square meter radiates at this temperature, in watts. */
    static double radiates(Temperature temperature) {
        double kelvin = celsius(temperature) + 273.15;
        return SIGMA * Math.pow(kelvin, 4);
    }

    /** Step 1: the temperature at which every square meter radiates this many watts. */
    static Temperature balance(double watts) {
        double kelvin = Math.pow(watts / SIGMA, 0.25);
        return new Temperature(kelvin - 273.15, Temperature.Unit.degC);
    }

    /** Step 2: how much more energy the Earth takes in than in 1750, with this much CO2 in the air. */
    static double co2(double ppm) {
        return 5.35 * Math.log(ppm / YEARS.getFirst().co2());
    }

    /** Step 3: these causes of one year together, in watts per square meter. */
    static double extra(ClimateYear year, Set<Cause> causes) {
        return causes.stream().mapToDouble(year.causes()::get).sum();
    }

    /** Step 4: the temperature of every year, if only these causes existed. */
    static List<Double> warming(Set<Cause> causes) {
        List<Double> extra = new ArrayList<>();
        for (ClimateYear year : YEARS) {
            extra.add(extra(year, causes));
        }
        return simulate(extra);
    }

    /** Step 4: from the energy of every year to the temperature at the end of it, compared to the average of 1850 to 1900. */
    static List<Double> simulate(List<Double> extra) {
        List<Double> temperatures = new ArrayList<>();
        ClimateBox.State now = ClimateBox.START;
        for (double watts : extra) {
            now = ClimateBox.AVERAGE.after(now, watts, ONE_YEAR);
            temperatures.add(now.surface().si);
        }
        double start = average(temperatures, 1850, 1900);
        temperatures.replaceAll(degrees -> degrees - start);
        return temperatures;
    }

    /** Step 4: the average of these years. The first number of the list is 1750. */
    static double average(List<Double> temperatures, int from, int to) {
        return temperatures.subList(from - 1750, to - 1750 + 1).stream().mapToDouble(degrees -> degrees).average().orElseThrow();
    }

    /** What people measured. Before 1850, it is NaN: nobody knows. */
    static List<Double> measured() {
        return YEARS.stream().map(year -> year.measured().map(degrees -> degrees.si).orElse(Double.NaN)).toList();
    }

    /** Step 6: the causes of people until 2025, and after that in a straight line to this many watts in 2100. */
    static List<Double> future(double now, double in2100) {
        List<Double> extra = new ArrayList<>(YEARS.stream().map(year -> extra(year, PEOPLE)).toList());
        for (int year = 2026; year <= 2100; year++) {
            extra.add(now + (in2100 - now) * (year - 2025) / 75);
        }
        return simulate(extra);
    }

    /** Step 5: people, nature, and what was measured. */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("Who did it?");
        chart.setXAxis("Year");
        chart.setYAxis("Degrees warmer than in 1850 to 1900");
        List<Double> measured = measured();
        List<Double> people = warming(PEOPLE);
        List<Double> nature = warming(NATURE);
        List<Double> all = warming(ALL);
        for (int year = 1850; year <= 2025; year++) {
            chart.addPoint("Measured", year, measured.get(year - 1750));
            chart.addPoint("Only nature", year, nature.get(year - 1750));
            chart.addPoint("Only people", year, people.get(year - 1750));
            chart.addPoint("Both", year, all.get(year - 1750));
        }
        return chart;
    }

    private static void report(String name, Set<Cause> causes) {
        System.out.printf("%s: %.2f degrees%n", name, average(warming(causes), 2016, 2025));
    }

    static double celsius(Temperature temperature) {
        return temperature.getInUnit(Temperature.Unit.degC);
    }
}
