# Natural Earth

- **What:** the land of the whole Earth, 1:110 million, `land.csv`.
- **Made by:** [Natural Earth](https://www.naturalearthdata.com), by Tom Patterson, Nathaniel Vaughn Kelso and many others
- **License:** public domain. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Made with Natural Earth."
- **From:** version 5.1.2 of [the land](https://raw.githubusercontent.com/nvkelso/natural-earth-vector/v5.1.2/geojson/ne_110m_land.geojson), downloaded on 26 December 2026. The file is the same as in [JQuanta Geography](https://github.com/jquanta/jquanta-geography)
- **What we changed:** the program [natural_earth.py](https://github.com/jquanta/jquanta-geography/blob/master/tools/natural_earth.py) of JQuanta Geography turns it into a list of latitudes and longitudes, with three digits after the point. In the file, the map ends at 180 degrees, and at the South Pole. We joined the land again there.
- **Good to know:** this is a map for the whole world, so it is rough. A coast can be tens of kilometers off, and small islands and narrow seas are missing, such as the Gulf of Suez. Never use it to navigate.
