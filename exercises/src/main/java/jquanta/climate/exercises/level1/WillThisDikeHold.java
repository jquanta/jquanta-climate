package jquanta.climate.exercises.level1;

import jquanta.climate.coast.Dike;
import jquanta.climate.coast.StormSurge;
import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import org.djunits.quantity.*;

/** Solution of the exercise in exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md. */
public class WillThisDikeHold {

    static final Dike DIKE = Dike.WESTKAPELLE;
    /** The sea comes this high about once a year. */
    static final Length ONCE_A_YEAR = new Length(3.30, Length.Unit.m);
    /** A storm that is ten times as rare comes this much higher. */
    static final Length TEN_TIMES_RARER = new Length(0.55, Length.Unit.m);

    public static void main(String[] args) {
        // Step 1
        for (StormSurge surge : StormSurge.VLISSINGEN) {
            System.out.printf("Once in %.1f years: %.2f m, our rule says %.2f m%n", surge.onceInYears(), surge.level().si,
                    level(surge.onceInYears()).si);
        }
        surgeChart().show();
        System.out.printf("Once in 4000 years: %.2f m. The storm of 1953: once in %.0f years%n", level(4000).si,
                onceInYears(meters(4.55)));

        // Step 2 and 3
        for (double years : new double[] {1, 10, 100, 1000, 10_000}) {
            Length level = level(years);
            System.out.printf("Once in %.0f years: sea %.2f m, waves %.2f m, up the dike %.2f m, to %.2f m, left %.2f m%n", years,
                    level.si, waves(level).si, runUp(waves(level)).si, highest(level).si, left(level).si);
        }

        // Step 4
        for (double years : new double[] {100, 1000, 10_000}) {
            System.out.printf("Once in %.0f years, in a life of 80 years: %s%n", years, chanceInLife(years, 80));
        }

        // Step 5
        for (double rise : new double[] {0, 0.55, 1}) {
            Length level = level(100);
            System.out.printf("Sea %.2f m higher: 4.40 m is once in %.1f years, and once in 10,000 years there is %.2f m left%n", rise,
                    onceInYears(level.subtract(meters(rise))), left(level(10_000).add(meters(rise))).si);
        }
        System.out.printf("The first drop over the top: sea %.2f m higher%n", firstDrop().si);

        // Step 6
        Length level = level(100);
        System.out.printf("Push: %.0f kN, like %.0f tons. To slide: %.0f kN, %.0f times as much. One meter is %.0f tons%n",
                DIKE.pushOnOneMeter(level).si / 1000, DIKE.pushOnOneMeter(level).si / 9.81 / 1000,
                DIKE.neededToSlide().si / 1000, DIKE.neededToSlide().divide(DIKE.pushOnOneMeter(level)).si,
                DIKE.massOfOneMeter().getInUnit(Mass.Unit.t));

        // Extra challenges
        Dike steep = new Dike(DIKE.crest(), DIKE.foot(), DIKE.crestWidth(), 1.0 / 3, DIKE.innerSlope());
        System.out.printf("A slope of 1 in 3: %.2f m up the dike%n", waves(level).scaleBy(8 * steep.outerSlope()).si);
    }

    /** Step 1: how high the sea comes once in this many years. */
    static Length level(double onceInYears) {
        return ONCE_A_YEAR.add(TEN_TIMES_RARER.scaleBy(Math.log10(onceInYears)));
    }

    /** Step 1: the other way around. Once in how many years does the sea come this high? */
    static double onceInYears(Length level) {
        return Math.pow(10, level.subtract(ONCE_A_YEAR).divide(TEN_TIMES_RARER).si);
    }

    /** Step 2: the waves at the dike are half as high as the water is deep. Higher ones break before they get there. */
    static Length waves(Length level) {
        return DIKE.depth(level).scaleBy(0.5);
    }

    /** Step 2: how far these waves run up the dike, measured straight up. */
    static Length runUp(Length waves) {
        return waves.scaleBy(8 * DIKE.outerSlope());
    }

    /** Step 3: the highest place that gets wet. */
    static Length highest(Length level) {
        return level.add(runUp(waves(level)));
    }

    /** Step 3: how much of the dike is left above that. Less than zero: the water comes over the top. */
    static Length left(Length level) {
        return DIKE.crest().subtract(highest(level));
    }

    /** Step 4: the chance that you see such a storm at least once in this many years. */
    static Probability chanceInLife(double onceInYears, int years) {
        return new Probability(1 / onceInYears).atLeastOnce(years);
    }

    /** Step 5: how much the sea can rise, before the storm of once in 10,000 years comes over the top. In steps of 1 cm. */
    static Length firstDrop() {
        Length rise = Length.ZERO;
        while (left(level(10_000).add(rise)).si > 0) {
            rise = rise.add(new Length(1, Length.Unit.cm));
        }
        return rise;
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
