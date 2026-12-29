# ERA5, from the Copernicus Climate Change Service

- **What:** the pressure high in the air around 15 hurricanes, at 542 moments, `heights.csv`. The numbers say how many meters you have to climb until the pressure is 600 hectopascal
- **Made by:** the [Copernicus Climate Change Service](https://cds.climate.copernicus.eu/datasets/reanalysis-era5-pressure-levels), of the European Union, carried out by ECMWF
- **License:** Creative Commons Attribution 4.0 (CC BY 4.0), [since 2 July 2025](https://forum.ecmwf.int/t/cc-by-licence-to-replace-licence-to-use-copernicus-products-on-02-july-2025/13464). The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Contains modified Copernicus Climate Change Service information 2026"
- **From:** the [public copy at Google Cloud](https://github.com/google-research/arco-era5), downloaded on 29 December 2026. Neither the European Commission nor ECMWF is responsible for how we use it
- **What we changed:** the program [hurricanes.py](../../../../../../../tools/hurricanes.py) cuts a square around each storm, with one number for every 1.5 degrees. It divides the numbers of ERA5 by 9.80665, to make meters of them, and rounds them.
- **Good to know:** ERA5 is made afterwards, from a computer model and millions of measurements. A forecaster at the time knew less. And 1.5 degrees is about 170 kilometers, so the hole in the middle of a hurricane is much deeper in real life.
