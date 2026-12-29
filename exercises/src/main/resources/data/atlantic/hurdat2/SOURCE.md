# HURDAT2, the hurricanes of the Atlantic Ocean

- **What:** the road of all 946 tropical storms and hurricanes from 1950 to 2025, `hurricanes.csv`: every six hours the place of the center, and the strongest wind
- **Made by:** the [National Hurricane Center](https://www.nhc.noaa.gov/data/) of the United States
- **License:** public domain. More about it is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Hurricanes: NOAA National Hurricane Center, HURDAT2"
- **From:** the [copy of DataHub](https://github.com/datasets/atlantic-hurricanes), of 22 November 2026, downloaded on 29 December 2026
- **What we changed:** the program [hurricanes.py](../../../../../../../tools/hurricanes.py) takes the storms since 1950, and only the lines of 0, 6, 12 and 18 o'clock. It leaves out storms that never became a tropical storm, and everything except the place, the wind and the kind of storm. So this is not an official file of the National Hurricane Center.
- **Good to know:** the experts look at every storm again after the season, so these roads are better than what people knew at that moment. Far out at sea, the storms before the time of satellites, around 1966, are less certain.
