# What changed

Every version of JQuanta Climate, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.1.0

Not released yet.

The first version, with a dike, real hurricanes and the climate since 1750.

### The exercises

- [Will this dike hold?](https://jquanta.dev/climate/exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.html): find the pattern in the highest seas, and test a dike with waves and a rising sea.
- [Where is the hurricane headed next?](https://jquanta.dev/climate/exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.html): make three forecasts, and test them on 15 real hurricanes.
- [Why does the Earth get warmer?](https://jquanta.dev/climate/exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.html): build a small Earth, and let seven causes go one by one.

### The website

- [The homepage](https://jquanta.dev/climate/) shows all exercises.
- [For teachers](https://jquanta.dev/climate/docs/for_teachers.html) shows which topics the exercises cover, what they build on, and helps you choose an exercise, do it for real, and discuss it.

### The library

- `HurricaneTrack` is the road of a storm, and `PressureField` the pressure high in the air around it. `Coriolis` tells what the turning Earth does to the wind.
- `StormSurge` tells how high the sea comes, and how rare that is. `Dike` knows how hard the sea pushes against it.
- `ClimateYear` has seven causes that warm or cool the Earth in one year, and the measured temperature. `ClimateBox` is a small Earth of two boxes of water, that slowly gets warmer.
