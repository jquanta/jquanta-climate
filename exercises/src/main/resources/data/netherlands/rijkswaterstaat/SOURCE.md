# The Meuse at Maastricht (Rijkswaterstaat)

- **What:** the water in the Meuse at Maastricht, in cubic meters per second, for every hour from 13 to 21 July 2021: `meuse_maastricht_july_2021.csv`
- **Made by:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl), which takes care of the large rivers of the Netherlands
- **License:** public domain, see [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: Rijkswaterstaat."
- **From:** the [web service of Rijkswaterstaat](https://rijkswaterstaatdata.nl/waterdata/), the place `maastricht.sintpieter`, downloaded on 26 December 2026
- **What we changed:** the program [meuse.py](../../../../../../../tools/meuse.py) takes the average of the six measurements in every hour, and counts the hours from 13 July at 0:00 on the clocks in Maastricht.
- **Good to know:** all these numbers have been checked by Rijkswaterstaat. The highest one, of ten minutes, is 3,310 cubic meters per second, on 15 July at 23:10. In some reports, you find numbers from 3,260 to 3,310. Before the flood, the numbers go up and down, because of the weirs in the river.

# The sea at Vlissingen (Rijkswaterstaat)

- **What:** the height of the sea at Vlissingen, in centimeters above NAP, which is about the average height of the sea:
  - `sea_vlissingen_december_2023.csv`: every ten minutes in December 2023, measured, and the tide that Rijkswaterstaat calculated
  - `sea_vlissingen_february_1953.csv`: the same, for every hour from 25 January to 5 February 1953, around the flood
  - `high_tides_vlissingen_2026.csv`: the time and the height of all 705 high tides of 2026, from the calculated tide
- **Made by:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl), which looks after the water of the Netherlands
- **License:** public domain, see [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: Rijkswaterstaat."
- **From:** the [web service of Rijkswaterstaat](https://rijkswaterstaatdata.nl/waterdata/), the place `vlissingen`, downloaded on 29 December 2026
- **What we changed:** the program [tides.py](../../../../../../../tools/tides.py) puts the measured height and the tide of the same moment on one line, and the first line has the names of the columns with their units. All times are winter time in the Netherlands. We didn't change or leave out any height. A high tide of 2026 is a moment when the calculated tide is higher than in the three hours before and after it. If it stays at the top for a while, it is the first moment.
- **Good to know:**
  - Rijkswaterstaat has checked the measured heights of December 2023. It has not checked the hourly heights of 1953. 96 of those hours are also in a list for every three hours that has been checked: they are all the same.
  - The heights of 1953 were measured 40 minutes after every hour. The highest one is 453 centimeters. The official top of that night is 455, because the sea was at its highest between two measurements.
  - The tide of 1953 was calculated long after the flood.
