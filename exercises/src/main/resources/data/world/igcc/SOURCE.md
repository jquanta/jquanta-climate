# Indicators of Global Climate Change 2025

- **What:** for every year from 1750 to 2025: how much CO₂ was in the air, how much energy each of seven causes added or took away, and since 1850 the measured temperature, `years.csv`
- **Made by:** Piers Forster and many other scientists, in [Indicators of Global Climate Change 2025](https://essd.copernicus.org/articles/18/3889/2026/). They use the methods of the IPCC, and make a new version every year
- **License:** Creative Commons Attribution 4.0 (CC BY 4.0). The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Climate data: Indicators of Global Climate Change 2025, CC BY 4.0"
- **From:** [their data on GitHub](https://github.com/ClimateIndicator/data), downloaded on 29 December 2026. Every version is also [on Zenodo](https://doi.org/10.5281/zenodo.7883757)
- **What we changed:** the program [climate.py](../../../../../../../tools/climate.py) adds up small causes to seven groups. Between 1750 and 1850, their list has no CO₂ for each year, so there, we draw a straight line.
- **Good to know:**
  - The numbers are the best estimates. For smoke, the real number can be much larger or smaller.
  - Volcanoes are compared to their average, so in a quiet year, they are a bit above zero.
  - The temperature is the average of the whole Earth, compared to the average of 1850 to 1900.
