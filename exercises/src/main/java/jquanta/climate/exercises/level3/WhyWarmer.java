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

/**
 * Exercise: who makes the Earth warmer?
 *
 * The assignment is in exercises/docs/level-3/1_why_does_the_earth_get_warmer. Every method below
 * that says TODO is yours to finish.
 */
public class WhyWarmer {

    /** Every year from 1750 to 2025: seven causes, and what people measured. */
    static final List<ClimateYear> YEARS = ClimateYear.fromResource("/data/world/igcc/years.csv");
    static final Duration ONE_YEAR = new Duration(365.25, Duration.Unit.day);

    /** What the Earth takes in from the Sun, on average over day and night: 340 watts, minus the 29.4% that is reflected. */
    static final double TAKES_IN = 1361.0 / 4 * (1 - 0.294);
    /** The Stefan-Boltzmann constant, in W/(m² K⁴). */
    static final double SIGMA = 5.670374419e-8;

    public static void main(String[] args) {
        // Your program starts here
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
        return 0; // TODO
    }

    /** Step 1: the temperature at which every square meter radiates this many watts. */
    static Temperature balance(double watts) {
        return null; // TODO
    }

    /** Step 2: how much more energy the Earth takes in than in 1750, with this much CO2 in the air. */
    static double co2(double ppm) {
        return 0; // TODO
    }

    /** Step 3: these causes of one year together, in watts per square meter. */
    static double extra(ClimateYear year, Set<Cause> causes) {
        return 0; // TODO
    }

    /** Step 4: the temperature of every year, if only these causes existed. */
    static List<Double> warming(Set<Cause> causes) {
        return null; // TODO
    }

    /** Step 4: from the energy of every year to the temperature at the end of it, compared to the average of 1850 to 1900. */
    static List<Double> simulate(List<Double> extra) {
        return null; // TODO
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
        return null; // TODO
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

    static double celsius(Temperature temperature) {
        return temperature.getInUnit(Temperature.Unit.degC);
    }
}
