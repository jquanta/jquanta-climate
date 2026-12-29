"""Makes the causes and the temperature of every year: exercises/src/main/resources/data/world/igcc/years.csv.

    git clone --depth 1 https://github.com/ClimateIndicator/data tools/.cache/igcc
    python3 tools/climate.py

The numbers are from Indicators of Global Climate Change 2025, CC BY 4.0.
"""
import csv
import pathlib

HERE = pathlib.Path(__file__).parent
SOURCE = HERE / ".cache/igcc/data/base"
FOLDER = HERE.parent / "exercises/src/main/resources/data/world/igcc"
GROUPS = [["CO2"], ["CH4"], ["N2O", "halogen", "O3", "H2O_stratospheric"], ["aerosol-radiation_interactions", "aerosol-cloud_interactions"],
          ["land_use", "BC_on_snow", "contrails"], ["solar"], ["volcanic"]]


def read(name):
    return {int(float(row["time"])): row for row in csv.DictReader(open(SOURCE / name))}


def co2(air, year):
    """Between 1750 and 1850, the source has no numbers for each year. There, it is a straight line."""
    if year in air:
        return float(air[year]["CO2"])
    part = (year - 1750) / 100
    return float(air[1750]["CO2"]) * (1 - part) + float(air[1850]["CO2"]) * part


def main():
    causes = read("effective_radiative_forcing/ERF_best_aggregates.csv")
    air = read("greenhouse_gas_concentrations/ghg_concentrations.csv")
    warm = read("global_mean_temperatures/annual_averages.csv")
    FOLDER.mkdir(parents=True, exist_ok=True)
    with open(FOLDER / "years.csv", "w") as out:
        out.write("# What made the Earth warmer or colder since 1750. From Indicators of Global Climate Change 2025: see SOURCE.md.\n"
                  "# year, CO2 in ppm, then in watts per square meter: CO2, methane, other gases, smoke, land and planes, the Sun, volcanoes.\n"
                  "# The last number is the measured temperature: how many degrees warmer than the average of 1850 to 1900.\n")
        for year, row in causes.items():
            values = [sum(float(row[name]) for name in group) for group in GROUPS]
            assert abs(sum(values) - float(row["total"])) < .005, year
            line = [str(year), f"{co2(air, year):.1f}"] + [f"{value:.3f}" for value in values]
            out.write(", ".join(line + ([f"{float(warm[year]['GMST']):.3f}"] if year in warm else [])) + "\n")


if __name__ == "__main__":
    main()
