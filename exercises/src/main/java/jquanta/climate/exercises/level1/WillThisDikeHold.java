package jquanta.climate.exercises.level1;

import jquanta.climate.coast.Dike;
import jquanta.climate.coast.StormSurge;
import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/**
 * Exercise: does a dike hold in a storm that comes once in 100 years?
 *
 * The assignment is in exercises/docs/level-1/1_will_this_dike_hold. Every method below
 * that says TODO is yours to finish.
 */
public class WillThisDikeHold {

    static final Dike DIKE = Dike.WESTKAPELLE;
    /** The sea comes this high about once a year. */
    static final Length ONCE_A_YEAR = new Length(3.30, Length.Unit.m);
    /** A storm that is ten times as rare comes this much higher. */
    static final Length TEN_TIMES_RARER = new Length(0.55, Length.Unit.m);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how high the sea comes once in this many years. */
    static Length level(double onceInYears) {
        return null; // TODO
    }

    /** Step 1: the other way around. Once in how many years does the sea come this high? */
    static double onceInYears(Length level) {
        return 0; // TODO
    }

    /** Step 2: the waves at the dike are half as high as the water is deep. Higher ones break before they get there. */
    static Length waves(Length level) {
        return null; // TODO
    }

    /** Step 2: how far these waves run up the dike, measured straight up. */
    static Length runUp(Length waves) {
        return null; // TODO
    }

    /** Step 3: the highest place that gets wet. */
    static Length highest(Length level) {
        return null; // TODO
    }

    /** Step 3: how much of the dike is left above that. Less than zero: the water comes over the top. */
    static Length left(Length level) {
        return null; // TODO
    }

    /** Step 4: the chance that you see such a storm at least once in this many years. */
    static Probability chanceInLife(double onceInYears, int years) {
        return null; // TODO
    }

    /** Step 5: how much the sea can rise, before the storm of once in 10,000 years comes over the top. In steps of 1 cm. */
    static Length firstDrop() {
        return null; // TODO
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    /** Step 1: each step to the right is ten times as rare. */
    static SimpleChart surgeChart() {
        SimpleChart chart = new SimpleChart("How rare is a high sea?");
        chart.setXAxis("Zeros: 0 is once a year, 1 is once in 10, 2 is once in 100 years");
        chart.setYAxis("The sea at Vlissingen", Length.Unit.m);
        for (StormSurge surge : StormSurge.VLISSINGEN) {
            chart.addPoint("The table", Dimensionless.ofSi(Math.log10(surge.onceInYears())), surge.level());
            chart.addPoint("Our rule", Dimensionless.ofSi(Math.log10(surge.onceInYears())), level(surge.onceInYears()));
        }
        return chart;
    }
}
