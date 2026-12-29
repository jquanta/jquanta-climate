# For teachers: choose a climate exercise

**Eight exercises in which students answer a question about storms and the climate, with real data and a program of their own. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers and parents](https://jquanta.dev/docs/for_teachers.html) has everything that is the same for every subject: how you can help, how to install it, and what the three levels mean.

**On this page:** [Where to start](#where-to-start) · [What is different here](#what-is-different-here) · [What it builds on](#what-it-builds-on) · [What it covers](#what-it-covers) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## Where to start

- **They are new to Java:** begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. That program is almost finished. After that, do Will this dike hold?: most methods are one line each.
- **They know some Java:** choose what fits your lesson. Level 2 and 3 don't need level 1.

**The maths:** level 1 needs a slope, chance, and counting zeros: 10, 100, 1,000. Level 2 needs averages, percentages, angles and a slope, and the exercise about the tide needs a sine and a cosine. Level 3 needs a fourth power, a logarithm, and a model that goes on in small steps. Java does the hard parts.

## What is different here

**You can't do the experiment.** Nobody can stop a hurricane, or make a second Earth without people. So climate scientists build a model, and compare it with what happened. In every exercise, students do the same, and they see where their model is wrong.

**The data are real.** Students work with 946 storms, the highest seas of the Netherlands, the tide at Vlissingen, the rain of July 2021, and the temperature of the Earth since 1850. The data are in the download, and they don't change: everybody gets the same answers, also next year. [The table on GitHub](https://github.com/jquanta/jquanta-climate#real-data) shows who made them, and what you may do with them. After the first run, everything works offline, except the map behind the storm and the rain: that is OpenStreetMap. Without internet, it is missing, but the water and the answers are still right.

**Some of it is about disasters.** 1,836 people died in the Netherlands in 1953, 1,392 in hurricane Katrina, and more than 200 in Belgium and Germany in the floods of 2021. If somebody in your class has lived through a flood or a storm, tell them before you start what it is about.

**The climate is not a matter of opinion, but what to do about it is.** Why does the Earth get warmer? lets the numbers speak about who did it, and says how sure we are. What a country should do now is a question for a discussion, and the page keeps the two apart.

## What it builds on

Climate science isn't on its own. It takes ideas from several subjects and puts them to work on one planet, so it lies on top of them: see [the three tiers](https://jquanta.dev/docs/architecture.html#three-tiers). Students don't have to do those subjects first. Every exercise explains what it needs. But if an idea is new, this is where to practice it.

| Subject | The ideas that you need | Where |
|---|---|---|
| [Physics](https://jquanta.dev/physics/) | Speed, pressure, force, heat that is radiated. [How warm should the Earth be?](https://jquanta.dev/physics/exercises/docs/level-1/17_how_warm_should_the_earth_be/how_warm_should_the_earth_be.html) is a short start | All exercises, except the two about water on land |
| [Geography](https://jquanta.dev/geography/) | Latitude and longitude, distances on a round Earth, the coast, rivers. [How much water is a shower?](https://jquanta.dev/geography/exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.html) is a short start | Will this dike hold?, Where is the hurricane headed next?, Which part of the Netherlands is below the storm?, When is it high tide tomorrow?, When does the rain from the Ardennes reach Maastricht? |
| [Maths](https://jquanta.dev/maths/) | Averages, chance, lines that go on, and waves | Will this dike hold?, Where is the hurricane headed next?, When is it high tide tomorrow? |
| [Chemistry](https://jquanta.dev/chemistry/) | Burning coal, oil and gas gives CO₂ | Why does the Earth get warmer? |

## What it covers

The topics below come back in geography and physics. An exercise shows one part of a topic, and doesn't replace a chapter.

| Topic | Exercises | In the library |
|---|---|---|
| Storms at sea, and dikes | [Will this dike hold?](../exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md) | `StormSurge`, `Dike` |
| How rare is rare: once in 100 years | [Will this dike hold?](../exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md) | `StormSurge` |
| The tide, the Moon and the Sun | [When is it high tide tomorrow?](../exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.md) | `SeaLevel` |
| What a storm adds to the tide | [When is it high tide tomorrow?](../exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.md) | `SeaLevel` |
| Pressure, wind and the turning Earth | [Where is the hurricane headed next?](../exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md) | `PressureField`, `Coriolis` |
| Hurricanes, and how sure a forecast is | [Where is the hurricane headed next?](../exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md) | `HurricaneTrack` |
| Greenhouse gases and the energy of the Earth | [Why does the Earth get warmer?](../exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md), [An Earth without air](../exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.md) | `ClimateBox`, `ClimateYear`. `Heat` is in JQuanta Physics |
| Volcanoes and the climate | [The year without a summer](../exercises/docs/level-3/3_the_year_without_a_summer/the_year_without_a_summer.md), [Why does the Earth get warmer?](../exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md) | `ClimateYear` |
| Tipping points | [An Earth without air](../exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.md) |  |
| A sea that rises | [Will this dike hold?](../exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md), [Which part of the Netherlands is below the storm?](../exercises/docs/level-2/2_below_the_storm/below_the_storm.md) | `ElevationGrid` |
| Rivers and floods | [When does the rain from the Ardennes reach Maastricht?](../exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.md) | `Watershed` |
| **Not yet** | Weather fronts, erosion, ice ages, currents in the ocean, droughts |  |

**In other subjects:** short exercises to begin with: [How warm should the Earth be?](https://jquanta.dev/physics/exercises/docs/level-1/17_how_warm_should_the_earth_be/how_warm_should_the_earth_be.html) in physics, and [How much water is a shower?](https://jquanta.dev/geography/exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.html) in geography. Also in geography: [Continents that fit](https://jquanta.dev/geography/exercises/docs/level-1/3_continents_that_fit/continents_that_fit.html), about the ground that moves.

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question.

### Level 1: from about 13 years old

| Exercise | The Earth | Java | Stop after |
|---|---|---|---|
| [1. Will this dike hold?](../exercises/docs/level-1/1_will_this_dike_hold/will_this_dike_hold.md) | Storms at sea, waves, and a rising sea | Methods that use each other, a `while` loop, chance | Step 3 |

### Level 2: from about 15 years old

| Exercise | The Earth | Java | Stop after |
|---|---|---|---|
| [1. Where is the hurricane headed next?](../exercises/docs/level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md) | Pressure, wind, and what the turning Earth does | An `interface`, records, lists, a fair test | Step 5 |
| [2. Which part of the Netherlands is below the storm?](../exercises/docs/level-2/2_below_the_storm/below_the_storm.md) | The height of land and sea, the rising sea, dikes | A set, a queue, letting water run over a map | Step 3 |
| [3. When is it high tide tomorrow?](../exercises/docs/level-2/3_when_is_it_high_tide_tomorrow/when_is_it_high_tide_tomorrow.md) | The tide, spring tide and neap tide, the surge of a storm | Dates and times, finding a wave in real numbers, learning and testing | Step 5 |

### Level 3: from about 17 years old

| Exercise | The Earth | Java | Stop after |
|---|---|---|---|
| [1. Why does the Earth get warmer?](../exercises/docs/level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md) | The energy that comes in and goes out, seven causes, a slow sea | A simulation that remembers something, an `EnumSet` | Step 5 |
| [2. An Earth without air](../exercises/docs/level-3/2_an_earth_without_air/an_earth_without_air.md) | Radiation, the greenhouse effect, tipping points | Binary search, a simulation, from an empty file | Step 4 |
| [3. The year without a summer](../exercises/docs/level-3/3_the_year_without_a_summer/the_year_without_a_summer.md) | Energy balance, heat capacity, why the sea is slow | Records, a simulation of ten years, one method for three planets, from an empty file | Step 5 |
| [4. When does the rain from the Ardennes reach Maastricht?](../exercises/docs/level-3/4_rain_to_maastricht/rain_to_maastricht.md) | River basins, why a flood comes later than the rain | Lists of numbers, a model with buckets, finding the best value | Step 4 |

**Do these first:** it helps to do

- Will this dike hold? before Which part of the Netherlands is below the storm? First the dike, and then the land behind it
- Will this dike hold? before When is it high tide tomorrow? Then they know how rare the storm of 1953 is
- [How warm should the Earth be?](https://jquanta.dev/physics/exercises/docs/level-1/17_how_warm_should_the_earth_be/how_warm_should_the_earth_be.html), in JQuanta Physics, before An Earth without air. It is the first step, for level 1
- An Earth without air before The year without a summer. It is the same Earth
- An Earth without air before Why does the Earth get warmer?, if you want to know how greenhouse gases work inside
- [How much water is a shower?](https://jquanta.dev/geography/exercises/docs/level-1/4_how_much_water_is_a_shower/how_much_water_is_a_shower.html), in JQuanta Geography, before When does the rain from the Ardennes reach Maastricht?

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| Will this dike hold? | Build two dikes of wet sand in a tray, a steep one and a flat one. Make waves with a ruler. On which one do they come higher? | A tray, sand, water, a ruler |
| Where is the hurricane headed next? | Two students sit on a merry-go-round, and roll a ball to each other. It bends away! | A playground, a ball |
| Which part of the Netherlands is below the storm? | Make a landscape with a deep hole behind a wall. Fill the tray with water, slowly, and see when the hole gets wet | A tray, clay, water |
| When is it high tide tomorrow? | Look up tomorrow's high tide for a harbor near you, and the one of the day after. How many minutes later is it? Then write down for a week at what time the Moon is in the south. It gets later by about as much | The tide table of a harbor, a compass |
| Why does the Earth get warmer? | Fill two glasses with water, a small and a large one, and put them in the Sun. Measure every ten minutes. The large one is the sea | Two glasses, a thermometer |
| An Earth without air | On a cold evening, hold your hand above the ground in the open, and under a tree. Or compare the frost on the grass in both places the next morning. The tree is a blanket | A clear, cold night |
| The year without a summer | Put a glass of water and an empty glass in the fridge, each with a thermometer. Write down both temperatures every two minutes. Which one follows the fridge, and which one is late? | Two glasses, two thermometers, a fridge |
| When does the rain from the Ardennes reach Maastricht? | Make a small hole in a cup, pour water in it all at once, and write down every ten seconds how much came out | Cups, a measuring jug, a stopwatch |

**Take care:** push a merry-go-round slowly, and hold on with one hand.

## Questions to discuss

**Guess, and then be surprised**

- **Will this dike hold?, step 4:** "once in 100 years" is more likely than not in one life. What would be better words for it?
- **Where is the hurricane headed next?, step 3:** the wind doesn't blow from high to low pressure. Why does it feel wrong?
- **Which part of the Netherlands is below the storm?, step 2:** why does one meter matter so much here, and hardly in a country with mountains?
- **When is it high tide tomorrow?, step 2:** the numbers know that there is a Moon. What else could you find in a list of numbers, without looking for it?
- **Why does the Earth get warmer?, step 5:** smoke makes people ill, and it cools the Earth. What happens when the air gets clean?
- **The year without a summer, step 4:** the haze was at its thickest in July 1815. When was it the coldest?
- **When does the rain from the Ardennes reach Maastricht?, step 1:** the rain had two tops. Where did the second top of the river go?

**Can you trust the numbers?**

- **Will this dike hold?, step 1:** people have measured for less than 200 years. How can a table say something about 10,000 years?
- **Where is the hurricane headed next?, step 4:** each forecast wins on one day. How can you use that to mislead people?
- **Which part of the Netherlands is below the storm?, step 5:** the real flood was about ten times smaller. Is our map wrong, or does it answer another question?
- **When is it high tide tomorrow?, step 1:** four high tides were wrong, but no number was. When may you throw a number away?
- **When is it high tide tomorrow?, step 5:** one day was right to the minute. Why does that prove so little?
- **Why does the Earth get warmer?, step 4:** the model gets a bit too warm. Is it wrong, or good enough?
- **An Earth without air, step 4:** we chose the number 0.78 because it gives the right answer. What does the program prove then?
- **The year without a summer, step 6:** the summer of 1816 fits exactly. Is that proof?
- **When does the rain from the Ardennes reach Maastricht?, step 4:** the total is right, but the parts aren't. When is a model like this good enough?

**What would you choose?**

- **Will this dike hold?, step 5:** a higher dike costs money and houses. How safe is safe enough, and who pays?
- **When is it high tide tomorrow?, step 6:** a storm barrier also stops the ships. You are not sure that the sea gets too high. When do you close it?
- **Where is the hurricane headed next?, step 6:** if you warn too often, people stay at home the next time. When do you tell a city to leave?
- **Why does the Earth get warmer?, step 6:** who should begin: the countries that burned the most in the past, or the ones that burn the most now?
- **When does the rain from the Ardennes reach Maastricht?, step 7:** you have money for a better warning, or for more room for the river. What do you choose?

## Solutions and tests

The complete programs are on the branch `solutions`: [see the solutions](https://github.com/jquanta/jquanta-climate/tree/solutions/exercises/src/main/java/jquanta/climate/exercises), in a folder for each level, [see their tests](https://github.com/jquanta/jquanta-climate/tree/solutions/exercises/src/test/java/jquanta/climate/exercises), or [download everything](https://github.com/jquanta/jquanta-climate/archive/refs/heads/solutions.zip) to run them yourself.

**Tests for students:** an exercise with methods to fill in comes with tests for them, and students switch them on themselves. An Earth without air and The year without a summer start with an empty file, so there, the answers are on the page.
