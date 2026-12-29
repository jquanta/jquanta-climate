package jquanta.climate.balance;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Temperature;
import org.djunits.quantity.TemperatureDifference;

/// The whole Earth in two boxes of water: the top of the sea, with the air above it, and the deep sea. It is one of the smallest
/// climate models that works. It only knows how much warmer or colder it is than at the start.
///
/// When the Earth takes in more than it loses, the top gets warmer. A warmer Earth loses more, so after some time, there is a new
/// balance. But the deep sea takes in heat too, and that makes it slow.
///
/// ```
/// ClimateBox box = ClimateBox.AVERAGE;
/// ClimateBox.State now = ClimateBox.START;
/// now = box.after(now, 3.7, oneYear);
/// ```
///
/// @param topMeters      how many meters of water are in the top box
/// @param deepMeters     how many meters of water are in the deep box, if you spread it over the whole Earth
/// @param lossPerDegree  how many watts per square meter the Earth loses more, for every degree that it is warmer
/// @param toDeepPerDegree how many watts per square meter go down, for every degree that the top is warmer than the deep sea
public record ClimateBox(double topMeters, double deepMeters, double lossPerDegree, double toDeepPerDegree) {

    /// The average of 16 large climate models, by Olivier Geoffroy and others, in
    /// [Transient Climate Response in a Two-Layer Energy-Balance Model](https://doi.org/10.1175/JCLI-D-12-00195.1), 2013. As in
    /// JQuanta Physics, we wrote the heat that the sea can hold as meters of water.
    public static final ClimateBox AVERAGE = new ClimateBox(55, 800, 1.13, 0.73);

    /// Nothing has changed yet.
    public static final State START = new State(TemperatureDifference.ZERO, TemperatureDifference.ZERO);

    /// It takes this much energy, in joules, to make a cubic meter of water one degree warmer.
    private static final double CUBIC_METER = 1000 * 4184;
    private static final double LONGEST_STEP = new Duration(10, Duration.Unit.day).si();

    /// How much warmer it is than at the start.
    ///
    /// @param surface where we live: the top of the sea and the air
    /// @param deep    the deep sea
    public record State(TemperatureDifference surface, TemperatureDifference deep) {
    }

    /// The climate after some time in which the Earth gets some extra energy, or less than before.
    ///
    /// @param now         the climate at the beginning
    /// @param wattsPerM2 how much more the Earth takes in than it did at the start, on every square meter
    public State after(State now, double wattsPerM2, Duration time) {
        int steps = (int) Math.max(1, Math.ceil(time.si() / LONGEST_STEP));
        double seconds = time.si() / steps;
        double surface = now.surface.si();
        double deep = now.deep.si();
        for (int i = 0; i < steps; i++) {
            double down = toDeepPerDegree * (surface - deep);
            surface += (wattsPerM2 - lossPerDegree * surface - down) * seconds / (topMeters * CUBIC_METER);
            deep += down * seconds / (deepMeters * CUBIC_METER);
        }
        return new State(new TemperatureDifference(surface, Temperature.Unit.K),
                new TemperatureDifference(deep, Temperature.Unit.K));
    }

    /// Where it ends, if the extra energy stays the same for thousands of years.
    public TemperatureDifference inTheEnd(double wattsPerM2) {
        return new TemperatureDifference(wattsPerM2 / lossPerDegree, Temperature.Unit.K);
    }
}
