# What changed

Every version of JQuanta Climate, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.1.0

Not released yet.

The first version, with a dike, real hurricanes, the tide, two floods, and the climate since 1750.

### The exercises

- [Will this dike hold?](https://jquanta.dev/climate/exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.html): find the pattern in the highest seas, and test a dike with waves and a rising sea.
- [Where is the hurricane headed next?](https://jquanta.dev/climate/exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.html): make three forecasts, and test them on 15 real hurricanes.
- [Which part of the Netherlands is below the storm?](https://jquanta.dev/climate/exercises/docs/level-2/2_below_the_storm/below_the_storm.html): take away all dikes, let the sea run over a map with real heights, and move the sea up and down with a slider. It comes from JQuanta Geography.
- [When is it high tide tomorrow?](https://jquanta.dev/climate/exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.html): find the waves of the Moon and the Sun in the real heights of the sea, predict the high tides of tomorrow, and see what the storms of 1953 and 2023 added.
- [Why does the Earth get warmer?](https://jquanta.dev/climate/exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.html): build a small Earth, and let seven causes go one by one.
- [An Earth without air](https://jquanta.dev/climate/exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.html): find the temperature at which the Earth loses as much as it gets, give it a blanket of air, and let it freeze. It comes from JQuanta Physics.
- [The year without a summer](https://jquanta.dev/climate/exercises/docs/level-3/3_the_year_without_a_summer/the_year_without_a_summer.html): let Tambora erupt in 1815, and find out how the sea makes the cold smaller and later. It comes from JQuanta Physics.
- [When does the rain from the Ardennes reach Maastricht?](https://jquanta.dev/climate/exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.html): build the flood of July 2021 from the real rain, with a few buckets with a hole, and find out how early you could have known. It comes from JQuanta Geography.
- All exercises are easier to read. Before you start, you guess the answer from three choices. Almost every extra challenge has an answer now, and every page tells what is measured, what we chose, and what we left out.

### The website

- [The homepage](https://jquanta.dev/climate/) shows all exercises.
- [For teachers](https://jquanta.dev/climate/docs/for_teachers.html) shows which topics the exercises cover, what they build on, and helps you choose an exercise, do it for real, and discuss it.
- On many exercise pages, the names of data and of ready-made code are links now. One click shows you the numbers or the code on GitHub.

### The library

- `HurricaneTrack` is the road of a storm, and `PressureField` the pressure high in the air around it. `Coriolis` tells what the turning Earth does to the wind.
- `StormSurge` tells how high the sea comes, and how rare that is. `Dike` knows how hard the sea pushes against it.
- `SeaLevel` is the height of the sea at one moment, measured and with only the tide: read a whole list of them from a file. The header of the file tells the unit, such as `measured (cm)`.
- `ClimateYear` has seven causes that warm or cool the Earth in one year, and the measured temperature. `ClimateBox` is a small Earth of two boxes of water, that slowly gets warmer.
- `ElevationGrid` is a country in squares, with the height of the land and the people who live there: ask for the neighbors of a square, and let the water run from the open sea.
- `Watershed` is the land around a river, with the rain of every hour: read it from two files, let the storm come later, or stop the rain at the hour until which you know it.

### Uses

- Java 25, DJUnits 6.1.0, JQuanta Common 0.7.0 for the charts and maps, JQuanta Physics 0.2.0, and JQuanta Units 0.2.0 for the units in the data files.
