# Where is the hurricane headed next?

**It's Friday 26 August 2005. A hurricane has just crossed Florida, and now it's over warm water again. Millions of people live around that sea. Where will it be tomorrow?**

![A map of the Gulf of Mexico. Hurricane Katrina has crossed the south of Florida, from east to west. Three arrows with a question mark show where it could go next](which_way.svg)

Her name is Katrina. On Friday morning, the official forecast points at the north of Florida. On Friday evening, it points at New Orleans, hundreds of kilometers further west. Now the people there have less than three days.

You get what the forecasters had: the road until now, the storms of the past, and the pressure of the air. Can you say where Katrina goes?

- **Level:** 2, from about 15 years old
- **Weather:** pressure, wind, and why the turning Earth bends it
- **Java:** an `interface` for a forecast, records, lists, and testing which idea is the best
- **You get:** [all 946 storms](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/atlantic/hurdat2/hurricanes.csv) on the Atlantic Ocean since 1950, and [the pressure around 15 hurricanes](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/atlantic/era5/heights.csv)

## The science: a cork in a river

A hurricane looks strong, with winds of 200 km an hour. But that wind goes around in a circle. The storm as a whole has no engine to go anywhere. It floats along with the air around it, like a cork in a river. So if you know how the river of air flows, you know where the storm goes.

**Guess first:** you are going to forecast where hurricanes are tomorrow. How many kilometers wrong will you be, on average: **20**, **200** or **1,000**?

## Step 1: straight on

Open `exercises/src/main/java/jquanta/climate/exercises/level2/WhereIsItHeaded.java`. A `Moment` is a storm at one time. It knows where the storm was 12 hours before, where it is now, and where it will be tomorrow. That last one is only for checking!

The simplest idea: tomorrow, it does the same as today.

1. Finish the method `straightOn`. `moment.last12Hours()` is a `Movement`, and you need 24 hours. A movement has the methods `times(2)` and `from(place)`.
2. Finish the method `mistake`: how far is a forecast from the place where the storm really was?
3. How many kilometers wrong is it for Katrina, on Friday? And how wrong is it to say that she stays where she is?

<details>
<summary>Hint</summary>

```java
GeoPlace now = moment.now().place();
return moment.last12Hours().times(2).from(now);
```

`place.distanceTo(other)` gives a distance on the round Earth.

</details>

<details>
<summary>The answer</summary>

Straight on is **68 km** wrong. "She stays where she is" is 276 km wrong. That's not bad, for a forecast of one line!

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/climate/exercises/level2/WhereIsItHeadedTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: ask the past

Were there storms before at this place, that went in this direction? What did they do on the next day?

`HISTORY` has 16,636 moments of all storms. Finish the method `likeThis`. An old moment counts if all of this is true:

- the storm is from an earlier year
- it was less than 300 km from here
- its direction was less than 45 degrees different: `movement.angleTo(other)`

Then finish `asInHistory`: take the average of what those storms did on the next day. With fewer than 5 of them, go straight on.

How many moments do you find for Katrina on Friday? And how wrong is this forecast?

<details>
<summary>Hint</summary>

Begin with a movement of zero, and add the `nextDay()` of every old moment with `plus`. At the end, `times(1.0 / old.size())` makes it an average.

</details>

<details>
<summary>The answer</summary>

**22 moments**, of storms such as Betsy in 1965 and Andrew in 1992. The forecast is **191 km** wrong. Most of those storms turned more to the north. Katrina didn't.

</details>

Why only storms from earlier years? Because you may not look at the future. If Katrina herself is in your list, you cheat, and your forecast looks better than it is.

## Step 3: ask the air

Now we look for the river. High in the air, we ask: how high do you have to climb until the pressure is 600 hectopascal? That's about 60% of the pressure at the sea. Where that height is large, there is a lot of air. Where it is small, there is less.

So you get a landscape of air, with hills and valleys. You would expect the air to run down from the hills, like water. It wants to. But the Earth turns, and in the north, that bends everything to the right. In the end, the air doesn't go down the hill, but **around** it.

![Air wants to go from high to low pressure. The turning Earth bends it to the right, until it goes along between them, with the low pressure on its left](buys_ballot.svg)

Christophorus Buys Ballot showed it in 1857 with measurements in the Netherlands. In the north: **stand with your back to the wind, and the low pressure is on your left.** Try it next time when it's windy.

So the steeper the hill, the faster the wind:

**wind = gravity ÷ turning × slope**

The slope is a difference in height, divided by the distance. `Coriolis.parameter(latitude)` is the turning.

1. `around(moment, course)` gives you a place 700 km from the storm, on a compass course: 0 is north, 90 is east. Print the height in all four directions. On which side is the hill?
2. Which way will the wind blow? Think first!
3. Finish the method `wind`. The slope from south to north makes wind to the *west*. The slope from west to east makes wind to the *north*.
4. Finish `withTheWind`, and look at the map: `map(friday).show()`.

<details>
<summary>Hint: the wind</summary>

```java
PressureField field = field(moment);
double toNorth = field.heightAt(around(moment, 0)).si
        - field.heightAt(around(moment, 180)).si;
double turning = Coriolis.parameter(
        moment.now().place().latitude());
Speed east = new Speed(
        -GRAVITY / turning * toNorth / (2 * FAR.si),
        Speed.Unit.m_s);
// The wind to the north goes the same way, with the difference
// between east and west, and without the minus.
// A speed times a DAY is a length: east.multiply(DAY)
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of the pressure around Katrina. She is in a deep blue valley near Florida. In the north west is an orange hill. The three forecasts and the real place are all west of Florida](katrina_map.png)

The dark blue valley in the middle is the hurricane herself.

</details>

<details>
<summary>The answer</summary>

| Direction | Height |
|---|---|
| North | 4,444 m |
| East | 4,435 m |
| South | 4,428 m |
| West | 4,442 m |

The hill is in the north. So with your back to the wind, the low pressure on your left is the south: you look to the **west**. The air goes 1.8 meters per second to the west, and 0.8 to the south. The forecast is **121 km** wrong.

Only 16 meters of difference, over 1,400 km. That is a slope that nobody could see, and still it moves a hurricane.

</details>

Why do we look 700 km away, and not close by? Close by, you see mostly the hole of the hurricane itself, and not the river that carries it.

## Step 4: the days after

`moment(KATRINA, FRIDAY.plusDays(1))` is Saturday. Which idea is the best on Friday, Saturday, Sunday and Monday?

<details>
<summary>The answer</summary>

This is how many kilometers each of them is wrong after one day:

| Forecast made on | Straight on | As in history | With the wind |
|---|---|---|---|
| Friday | **68** | 191 | 121 |
| Saturday | 191 | **71** | 260 |
| Sunday | 399 | **281** | 321 |
| Monday | 231 | 284 | **150** |

Every idea wins at least once. On Sunday, all three are bad: Katrina turned north, and went much faster.

</details>

So if you look at one day, you can "prove" that any of the three is the best. You need more days, and more storms.

## Step 5: a fair test

`moments()` has 542 moments of 15 hurricanes, all with their pressure.

1. Finish `middle`: the average of the three forecasts.
2. Finish `averageMistake`, for one forecast and a list of moments. The forecasts are in `FORECASTS`.
3. Which of them wins? Say what you think, and then run it.

<details>
<summary>Hint</summary>

A `Forecast` is an `interface` with one method: `forecast.tomorrow(moment)`. That's why you can put methods in a `Map`, and give them to another method.

</details>

<details>
<summary>The answer</summary>

| Forecast | On average wrong |
|---|---|
| It stays where it is | 494 km |
| As in history | 240 km |
| Straight on | 183 km |
| With the wind | 181 km |
| The middle of the three | **165 km** |

So your ideas are 165 to 240 km wrong: about **200**.

The middle is better than each of the three! They make different mistakes: if one is too far to the left, another one is often too far to the right. Real forecasters do the same, with many large programs.

</details>

Now look at single storms. For Joaquin, the wind is much better than straight on: 167 km against 250. For Sandy, it's the other way around: 441 against 310. No forecast is always the best.

## Step 6: tell people

You can't say: "It will be exactly here." You don't know. So how do you tell people?

Finish the method `cone`: sort all mistakes, and find the distance that two out of three stay within. Draw a circle that large around your forecast.

<details>
<summary>The answer</summary>

**168 km.** The National Hurricane Center makes its famous cone in the same way, also with two out of three. In 2025, their circle for one day was 72 km.

</details>

So one time out of three, the center goes *outside* the circle. And a hurricane isn't a dot: the wind and the water reach hundreds of kilometers further. People often think that they are safe outside the cone. They aren't.

## What it means for people

On Friday evening, the forecast for New Orleans was nearly right. The sea came on Monday morning. The water broke through the walls around the city, and 1,392 people died in the whole area. About 80% of the people of New Orleans had left in time. But 100,000 people in the city had no car, and there was no good plan to get them out.

So a good forecast is only the first step. The people who hear it must believe it, and they must be able to leave. Since 2005, the mistake of the forecasts has become about half as large. That's two things at once: people can leave earlier, and fewer people have to leave for nothing.

## How sure is this?

- **From real sources:** the roads of the storms. In the 1950s, planes flew through them. Now, satellites watch them all day.
- **Calculated afterwards:** the pressure. ERA5 mixes a computer model with all measurements, also the ones that came in later. A forecaster in 2005 had a slightly worse map.
- **Our choice, and a bit unfair:** we tried heights of 500, 600 and 700 hectopascal, and distances from 300 to 900 km. We kept the best one for these 15 storms. With new storms, it will probably be a bit worse.

**Left out:**

- How the pressure changes during the day.
- That a storm pushes the air around it aside.

Real programs calculate both, for the whole Earth. After one day, the National Hurricane Center is about 64 km wrong, and you are 165 km wrong. And two out of three is about the past: the next storm hasn't read our list.

## Extra challenges

**Trust the best ones more.** Straight on and the wind are better than history. Count them twice, and history once. Does it help?

<details>
<summary>The answer</summary>

161 km, and it was 165. A small win.

</details>

**Look closer.** Use the last 6 hours for straight on, and not the last 12. Is newer better?

<details>
<summary>The answer</summary>

Yes: 167 km, and it was 183.

</details>

**Your own storm.** Take another hurricane, such as Irma, Dorian or Sandy, and look at the map of every day. Which idea is the best for your storm?

<details>
<summary>The answer</summary>

On average, they are this many kilometers wrong:

| Storm | Straight on | As in history | With the wind | The middle |
|---|---|---|---|---|
| Irma | 144 | 232 | 160 | **138** |
| Dorian | 170 | 217 | 198 | **164** |
| Sandy | **310** | 344 | 441 | 335 |

Of our 15 storms, the middle is the best for 8. And it is never worse than all three. Sandy was hard for all of them: on her last day, she turned to the west, toward the coast of New Jersey.

</details>

**South of the equator.** What does `Coriolis.parameter` say for −20 degrees? On which side is the low pressure there?

<details>
<summary>The answer</summary>

It's less than zero. So everything bends to the left, and with your back to the wind, the low pressure is on your right.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The roads of the storms:** HURDAT2, by the National Hurricane Center of the United States. See [the source](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/atlantic/hurdat2/SOURCE.md).
- **The pressure:** ERA5, by the Copernicus Climate Change Service of the European Union. See [the source](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/atlantic/era5/SOURCE.md).
- **Katrina on Friday:** [how the forecast moved west](https://weather.com/storms/hurricane/news/hurricane-katrina-forecast-shift-aug26-2005), by The Weather Channel, and the [report of the National Hurricane Center](https://biotech.law.lsu.edu/katrina/govdocs/TCR-AL122005_Katrina.pdf). The number of deaths is from its [later version](https://www.foxweather.com/extreme-weather/hurricane-katrina-maria-death-toll-adjustment).
- **Who could leave:** [the preparations for Katrina](https://en.wikipedia.org/wiki/Preparations_for_Hurricane_Katrina), on Wikipedia. The 80% is an estimate by the local media of that time.
- **How good the forecasts are:** the National Hurricane Center, about [the cone](https://www.nhc.noaa.gov/aboutcone.shtml) and [its mistakes in 2025](https://www.nhc.noaa.gov/verification/pdfs/Verification_2025.pdf). Between 1995 and 2004, it was 139 km after one day.
- **Buys Ballot:** the [KNMI](https://www.knmi.nl/kennis-en-datacentrum/uitleg/buys-ballot), in Dutch.

**Next:** [Which part of the Netherlands is below the storm?](../2_below_the_storm/below_the_storm.md), about a low country, a high sea, and the paint bucket of a drawing program.
