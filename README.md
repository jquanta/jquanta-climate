# JQuanta Climate

**Find out how storms and the climate work, in Java, with real data.** Test a dike, follow a hurricane, and find out who warms the Earth. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [Will this dike hold?](exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md) | 1 | Tonight comes a storm of once in 100 years. Do the people behind the dike have to leave? |
| [Where is the hurricane headed next?](exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md) | 2 | Go straight on, look at history, or follow the wind. Which forecast is the best? |
| [Why does the Earth get warmer?](exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md) | 3 | The Sun, volcanoes, smoke or people? Let the suspects go one by one. |

- **Start:** open `exercises/src/main/java/jquanta/climate/exercises/level1/WillThisDikeHold.java` and run it. You need Java 25 or newer.
- **To check that everything works:** `./mvnw test` in a terminal, or `.\mvnw test` on Windows. You need only Java: it gets Maven for you.
- **Library:** the folder `lib` knows the roads of hurricanes, the pressure of the air, storms at sea, dikes, and a small model of the climate. [JQuanta Common](https://github.com/jquanta/jquanta-common) does the math on a round Earth, and draws the maps and the charts.
- **Pages:** the [homepage](https://jquanta.dev/climate/) is `index.html`. There is also a page [for teachers](docs/for_teachers.md).
- **After changing the text:** `sh exercises/docs/make-html.sh` makes the pages again.

## Real data

All data are in `exercises/src/main/resources/data`, in a folder for each area, with a folder for each source in it. There, `SOURCE.md` tells where the data come from and what we changed, and `LICENSE.md` what you may do with them.

| Data | Area | Made by | License |
|---|---|---|---|
| [The roads of 946 storms](exercises/src/main/resources/data/atlantic/hurdat2/SOURCE.md) | The Atlantic Ocean | National Hurricane Center | Public domain |
| [The pressure high in the air](exercises/src/main/resources/data/atlantic/era5/SOURCE.md) | Around 15 hurricanes | Copernicus Climate Change Service | CC BY 4.0 |
| [What warmed the Earth since 1750](exercises/src/main/resources/data/world/igcc/SOURCE.md) | The whole world | Indicators of Global Climate Change | CC BY 4.0 |
| [The land](exercises/src/main/resources/data/world/natural-earth/SOURCE.md) | The whole world | Natural Earth | Public domain |

The programs that made these files are in `tools`. The heights of the sea at Vlissingen are numbers in the library, with their source next to them. Nothing here is a warning or a forecast: for a real storm, listen to your own weather institute.

## For parents and teachers

There is a solution for every exercise. To make cheating a bit less easy, they are not in this download, but on a separate branch: [`solutions`](https://github.com/jquanta/jquanta-climate/tree/solutions/exercises/src/main/java/jquanta/climate/exercises).

## Free to use

You may use, change and share the code and the texts under the [BSD 3-Clause license](LICENSE). The data have their own licenses, see the table above.
