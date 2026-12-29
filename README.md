# JQuanta Climate

**Find out how storms and the climate work, in Java, with real data.** Test a dike, follow a hurricane, predict the tide, build a flood, and find out who warms the Earth. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [Will this dike hold?](exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md) | 1 | Tonight comes a storm of once in 100 years. Do the people behind the dike have to leave? |
| [Where is the hurricane headed next?](exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md) | 2 | Go straight on, look at history, or follow the wind. Which forecast is the best? |
| [Which part of the Netherlands is below the storm?](exercises/docs/level-2/2_below_the_storm/below_the_storm.md) | 2 | Millions of people live lower than the sea. Take away all dikes: how far does the water come? |
| [When is it high tide tomorrow?](exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.md) | 2 | Find the Moon and the Sun in a month of heights of the sea. When do you get wet feet? |
| [Why does the Earth get warmer?](exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md) | 3 | The Sun, volcanoes, smoke or people? Let the suspects go one by one. |
| [An Earth without air](exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.md) | 3 | How cold would it be? And can the whole Earth freeze, while the Sun shines as always? |
| [The year without a summer](exercises/docs/level-3/3_the_year_without_a_summer/the_year_without_a_summer.md) | 3 | A volcano erupts in 1815, and in June 1816 it snows. How much colder did the Earth get, and why so late? |
| [When does the rain from the Ardennes reach Maastricht?](exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.md) | 3 | It rains very hard in the hills of Belgium. How many hours do people in Maastricht have? |

- **Start:** open `exercises/src/main/java/jquanta/climate/exercises/level1/WillThisDikeHold.java` and run it. You need Java 25 or newer.
- **To check that everything works:** `./mvnw test` in a terminal, or `.\mvnw test` on Windows. You need only Java: it gets Maven for you.
- **Library:** the folder `lib` knows the roads of hurricanes, the pressure of the air, storms at sea, the tide, dikes, the height of the land, the rain around a river, and a small model of the climate. [JQuanta Common](https://github.com/jquanta/jquanta-common) does the math on a round Earth, and draws the maps and the charts. Two exercises also use the formulas for heat, and the Sun and the planets, of [JQuanta Physics](https://github.com/jquanta/jquanta-physics).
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
| [The height of the land](exercises/src/main/resources/data/netherlands/ahn/SOURCE.md) | The Netherlands | AHN | CC0 1.0 |
| [The people in every square](exercises/src/main/resources/data/netherlands/cbs/SOURCE.md) | The Netherlands | CBS and Kadaster | CC BY 4.0 |
| [The Meuse at Maastricht, and the sea at Vlissingen](exercises/src/main/resources/data/netherlands/rijkswaterstaat/SOURCE.md) | The Netherlands | Rijkswaterstaat | Public domain |
| [The rain of July 2021](exercises/src/main/resources/data/belgium/rmi/SOURCE.md) | Belgium | RMI, SPW, HIC and VMM | CC BY 4.0 |
| [The land around the rivers](exercises/src/main/resources/data/belgium/spw/SOURCE.md) | Belgium | Service public de Wallonie | CC BY 4.0 |
| [The Meuse at the French border](exercises/src/main/resources/data/france/hubeau/SOURCE.md) | France | Service central Vigicrues, Hub'Eau | Open Licence 2.0 |

The programs that made these files are in `tools`. How rare a high sea is at Vlissingen, is a table in the library, with its source next to it. Nothing here is a warning or a forecast: for a real storm, listen to your own weather institute.

## For parents and teachers

There is a solution for every exercise. To make cheating a bit less easy, they are not in this download, but on a separate branch: [`solutions`](https://github.com/jquanta/jquanta-climate/tree/solutions/exercises/src/main/java/jquanta/climate/exercises).

## Free to use

You may use, change and share the code and the texts under the [BSD 3-Clause license](LICENSE). The data have their own licenses, see the table above.
