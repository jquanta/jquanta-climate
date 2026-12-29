package jquanta.climate.balance;

import jquanta.climate.Resources;
import org.djunits.quantity.Temperature;
import org.djunits.quantity.TemperatureDifference;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/// One year of the Earth: everything that made it warmer or colder, and the temperature that people measured.
///
/// @param year     such as 1991
/// @param co2      how many of a million particles of air are carbon dioxide
/// @param causes   how much more or less energy the Earth takes in than in 1750, because of each cause, in watts per square meter
/// @param measured how much warmer it was than the average of 1850 to 1900. Before 1850, nobody knows
public record ClimateYear(int year, double co2, Map<Cause, Double> causes, Optional<TemperatureDifference> measured) {

    /// Something that makes the Earth take in more energy, or less.
    public enum Cause {
        /// Carbon dioxide, from burning coal, oil, gas and forests.
        CO2(true),
        /// Methane, from cows, rice, waste and leaking gas.
        METHANE(true),
        /// Laughing gas, gases from fridges and spray cans, ozone, and some small ones.
        OTHER_GASES(true),
        /// Dust and droplets from smoke, in the air and in clouds. They stop sunlight, so this one is less than zero.
        SMOKE(true),
        /// Fields and cities instead of forests, soot on snow, and the trails of airplanes.
        LAND_AND_PLANES(true),
        /// The Sun, that is a tiny bit brighter in one year than in another.
        SUN(false),
        /// The haze of volcanoes, compared to an average year. So in a year without a large one, it is a bit more than zero.
        VOLCANOES(false);

        private final boolean human;

        Cause(boolean human) {
            this.human = human;
        }

        /// True if people cause it.
        public boolean human() {
            return human;
        }
    }

    /// Nobody can change the map afterwards.
    public ClimateYear {
        causes = Map.copyOf(causes);
    }

    /// Reads all years from a file in the folder src/main/resources of your project: the year, the CO₂, each cause in the order
    /// of [Cause], and the temperature. Before 1850, that last one is empty.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<ClimateYear> fromResource(String file) {
        return Resources.parts(file).stream().map(ClimateYear::read).toList();
    }

    private static ClimateYear read(String[] line) {
        Map<Cause, Double> causes = new EnumMap<>(Cause.class);
        Arrays.stream(Cause.values()).forEach(cause -> causes.put(cause, Double.parseDouble(line[2 + cause.ordinal()])));
        int last = 2 + Cause.values().length;
        return new ClimateYear(Integer.parseInt(line[0]), Double.parseDouble(line[1]), causes, line.length <= last
                ? Optional.empty()
                : Optional.of(new TemperatureDifference(Double.parseDouble(line[last]), Temperature.Unit.K)));
    }
}
