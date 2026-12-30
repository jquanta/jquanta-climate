# Why does the Earth get warmer?

**The Earth is 1.26 degrees warmer than in the time of the first trains. Some people say that it's the Sun. Others say volcanoes, or that it always goes up and down. Can you find out who did it, with a program of your own?**

![The Sun sends 340 watts to every square meter of the Earth. 100 are reflected, and 240 stay. The warm ground sends out 391 watts, but greenhouse gases keep a part of it, so that only 240 reach space](energy_balance.svg)

It is like a detective story. There are seven suspects, and each of them left traces: in ice, in old air, in the light of the Sun. For each year since 1750, scientists know how much energy each of them added, or took away. You build a small Earth in your computer. Then you let the suspects go one by one, and look at what happens.

- **Level:** 3, from about 17 years old
- **The Earth:** the energy that comes in and goes out, greenhouse gases, volcanoes and smoke
- **Java:** a simulation that remembers, an `EnumSet`, and comparing a model with measurements
- **You get:** seven causes for every year from 1750 to 2025, the measured temperature, and a model of the sea in two boxes

**Guess first:** suppose that people had changed nothing, and there were only the Sun and volcanoes. What would the Earth be now, compared to the time of the first trains: **a degree colder**, **about the same** or **half a degree warmer**?

## Step 1: an Earth of ice

The Sun gives every square meter of the Earth 340 watts, on average over day and night. Clouds, ice and sand reflect 29.4% of it. So the Earth takes in **240 watts** per square meter: `TAKES_IN`.

It must lose just as much, or it gets warmer and warmer. It can only do that by radiating heat into space. Everything warm does that, also you. The hotter, the more:

**watts per square meter = 5.67 × 10⁻⁸ × T⁴**, with T in kelvin

1. Open `exercises/src/main/java/jquanta/climate/exercises/level3/WhyWarmer.java`, and finish the method `radiates`.
2. Finish `balance`, the other way around: at which temperature do you lose this many watts?
3. How warm is an Earth that loses 240 watts?
4. The ground is really 15 °C on average. How much does it radiate?

<details>
<summary>Hint</summary>

Kelvin is Celsius plus 273.15. The method `celsius(temperature)` gives you the number. The opposite of a fourth power is `Math.pow(x, 0.25)`.

</details>

<details>
<summary>The answer</summary>

3. **−18 °C.** The sea would freeze.
4. **391 watts.** But only 240 leave the Earth. The other 151 are held back by the air: by greenhouse gases, mostly water vapor and CO₂, and by the clouds.

</details>

So greenhouse gases are not bad. Without them, there would be nobody here to ask questions. The question is what happens if you add more. For what they do to one planet, step by step, see [An Earth without air](../2_an_earth_without_air/an_earth_without_air.md).

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/climate/exercises/level3/WhyWarmerTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: more CO₂

In 1750, 278 of every million molecules in the air were CO₂. In 2025, it's 426. We write that as ppm: parts per million. More CO₂ keeps more heat. In 1998, scientists found a short formula for how much:

**extra watts per square meter = 5.35 × ln(CO₂ now ÷ CO₂ in 1750)**

1. Finish the method `co2`. How much is it for 425.6 ppm?
2. What if the CO₂ of 1750 doubles, to 556.8 ppm? And if it doubles again, to 1,113.6?
3. `ClimateBox.AVERAGE.inTheEnd(watts)` tells you how much warmer the Earth gets in the end. How much is it for these three?

<details>
<summary>The answer</summary>

| CO₂ | Extra energy | Warmer in the end |
|---|---|---|
| 425.6 ppm | 2.27 W/m² | 2.0 degrees |
| 556.8 ppm | 3.71 W/m² | 3.3 degrees |
| 1,113.6 ppm | 7.42 W/m² | 6.6 degrees |

Every time it doubles, you get the same extra. The first bit counts the most.

</details>

2.27 watts sounds like nothing: a small LED lamp on every square meter. But it burns day and night, on all 510 million square kilometers.

## Step 3: the suspects

[`YEARS`](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/world/igcc/years.csv) has all years. Each one has a `Map` with seven causes, in watts per square meter:

| Cause | What it is |
|---|---|
| `CO2` | from burning coal, oil, gas and forests |
| `METHANE` | from cows, rice, waste and leaking gas |
| `OTHER_GASES` | laughing gas, gases from fridges, ozone |
| `SMOKE` | dust and droplets that stop sunlight |
| `LAND_AND_PLANES` | fields instead of forests, soot on snow, trails of airplanes |
| `SUN` | a tiny bit brighter in some years |
| `VOLCANOES` | haze high in the air, after a large eruption |

1. Finish the method `extra`: add up only the causes that are in the set.
2. `PEOPLE` and `NATURE` are two such sets. How much is each of them in 2025?
3. Which cause is the largest? And which one cools the Earth the most in 2025?

<details>
<summary>The answer</summary>

2. People **3.10**, and nature **0.26** watts per square meter.
3. CO₂ is the largest, with 2.37. Smoke cools the most: −0.96. So dirty air hides a part of the warming.

</details>

The CO₂ here is a bit higher than in step 2. Newer research found that CO₂ does a little more than the formula of 1998 says.

## Step 4: a slow Earth

If you light a fire under a large pan of soup, it doesn't boil at once. The Earth is like that. Most of the heat goes into the sea.

[`ClimateBox`](https://github.com/jquanta/jquanta-climate/blob/master/lib/src/main/java/jquanta/climate/balance/ClimateBox.java) is an Earth of two boxes of water. The top box, of 55 meters, is the upper sea with the air. The deep box is 800 meters. When the top gets warmer, it loses more heat to space, and it also gives heat to the deep sea.

It remembers its state: how warm both boxes are. Every year, you give it the old state and the extra energy, and it gives you the new one:

```java
now = ClimateBox.AVERAGE.after(now, watts, ONE_YEAR);
```

1. Finish the method `simulate`. Begin with `ClimateBox.START`, go through all years, and keep the temperature of the top box: `now.surface().si`.
2. The measurements are compared with the average of 1850 to 1900, so do the same: subtract that average from all numbers.
3. Finish `warming`, for the causes in a set. How much warmer is it on average in 2016 to 2025, with all causes? What did people measure?

<details>
<summary>Hint</summary>

`average(temperatures, 1850, 1900)` is ready for you. To change every number in a list: `list.replaceAll(degrees -> degrees - start)`.

</details>

<details>
<summary>The answer</summary>

Your Earth gets **1.57** degrees warmer, and the measured one **1.26**. That's a bit too much, but look how little you put in: seven numbers for each year, and two boxes of water. Nobody told your program how warm it was.

</details>

## Step 5: who did it?

Now let the suspects go. How warm is it in 2016 to 2025 with only one group of causes? Try `NATURE`, `PEOPLE`, only the Sun, only the volcanoes, only CO₂, and everything without the smoke.

A set with one cause is `EnumSet.of(Cause.SUN)`. Then draw them: `chart().show()`.

<details>
<summary>What the chart should look like</summary>

![A chart from 1850 to 2025. The line of nature stays around zero, with dips after volcanoes. The line of people goes up after 1960. The measured temperature jumps up and down, and follows the line of both together](who_did_it.png)

</details>

<details>
<summary>The answer</summary>

| Causes | Warmer in 2016 to 2025 |
|---|---|
| Only nature | 0.16 degrees |
| Only the Sun | 0.01 degrees |
| Only volcanoes | 0.15 degrees |
| **Only people** | **1.41 degrees** |
| Only CO₂ | 1.13 degrees |
| Everything, without smoke | 2.21 degrees |

It was us. Without people, the Earth would be **about the same**: only 0.16 degrees warmer.

</details>

Why do volcanoes make it *warmer*? They don't. They cool the Earth for a few years. But there were several large ones between 1850 and 1900, and few in the last ten years. So compared to that time, there is less haze now.

That gives you a good test. In June 1991, the volcano Pinatubo in the Philippines exploded. Look at 1991 and 1992, in your model and in the measurements.

<details>
<summary>The answer</summary>

| Year | Your model | Measured |
|---|---|---|
| 1991 | 0.62 | 0.67 |
| 1992 | 0.45 | 0.47 |

Your small Earth feels a volcano, and it's nearly right. For Krakatau, in 1883, it's worse. Your model falls from 0.09 to −0.29 in two years, and the measurements only from 0.02 to −0.11.

</details>

## Step 6: the future

What happens until 2100 depends on what people do. `future(now, in2100)` goes in a straight line from the 3.10 watts of now to a number that you choose. Finish it, and try three futures:

- it stays the same: 3.10 watts
- it goes on: 6 watts in 2100
- it goes down: 2 watts in 2100

<details>
<summary>The answer</summary>

| Future | In 2050 | In 2100 |
|---|---|---|
| Down to 2 watts | 1.62 | 1.35 |
| It stays the same | 1.79 | 1.96 |
| On to 6 watts | 2.25 | 3.56 |

In 2050, there is still little difference between the first two. In 2100, it's large. And look at the second one: even if nothing changes any more, it gets warmer, because the deep sea is still catching up.

</details>

"It stays the same" sounds easy. It isn't. A large part of the CO₂ that you put in the air stays there for centuries, so people have to put much less in the air than now, only to keep it the same.

## What it means for people

In 2015, almost all countries agreed to stay well below 2 degrees, and to try for 1.5. In your model, "it goes on" passes 2 degrees in 2041.

What to do about it is not a question for a program. Who should begin: the countries that burned the most in the past, or the ones that burn the most now? How much may it cost, and for whom? People can disagree about that. But about who did it, the numbers are clear.

## How sure is this?

- **Measured:** the temperature since 1850, and the CO₂. Before 1958, the CO₂ comes from air bubbles in old ice.
- **From scientists, with some doubt:** the energy of each cause. For CO₂, they are quite sure. For smoke, they aren't: together, the causes of people are between 2.35 and 3.83 watts.
- **The average of 16 models:** the numbers of your two boxes. They say 3.3 degrees when CO₂ doubles, and the best estimate now is 3. That's one reason why your Earth gets too warm.

**Left out:**

- **Warm and cold years by chance**, such as El Niño. That's why the measured line jumps, and yours doesn't.
- **Places.** The land and the Arctic get warm much faster than the sea.

Your Earth gets about 0.3 degrees too warm. With better methods, scientists say that people caused 1.24 of the 1.26 degrees, and you found 1.41. The conclusion is the same.

## Extra challenges

**The year without a summer.** In 1815, the volcano Tambora exploded. How cold does your Earth get in the years after it?

<details>
<summary>The answer</summary>

1.5 degrees colder than in 1850 to 1900, in 1817. That's probably too much, like for Krakatau. You find out more in [The year without a summer](../3_the_year_without_a_summer/the_year_without_a_summer.md).

</details>

**Clean air.** Suppose that all smoke is gone from 2026 on, and the rest stays the same. How warm is it in 2050?

<details>
<summary>The answer</summary>

2.33 degrees, and not 1.79. Still, clean air saves millions of lives.

</details>

**Another Earth.** The third number of a `ClimateBox` says how many watts the Earth loses for every degree. Nobody knows it exactly: 0.93 and 1.48 are also possible. How much warming do people cause with these?

<details>
<summary>The answer</summary>

1.58 and 1.20 degrees. So also there, it was us.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The causes, the CO₂ and the temperature:** [Indicators of Global Climate Change 2025](https://essd.copernicus.org/articles/18/3889/2026/), by Piers Forster and many others. See [the source](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/world/igcc/SOURCE.md).
- **The formula for CO₂:** G. Myhre and others, [New estimates of radiative forcing due to well mixed greenhouse gases](https://doi.org/10.1029/98GL01908), 1998.
- **The two boxes:** O. Geoffroy and others, [Transient Climate Response in a Two-Layer Energy-Balance Model](https://doi.org/10.1175/JCLI-D-12-00195.1), 2013.
- **3 degrees when CO₂ doubles:** the [headline statements of the IPCC](https://www.ipcc.ch/report/ar6/wg1/downloads/report/IPCC_AR6_WGI_Headline_Statements.pdf), 2021.
- **Well below 2 degrees:** the [Paris Agreement](https://unfccc.int/process-and-meetings/the-paris-agreement).

**Next:** [An Earth without air](../2_an_earth_without_air/an_earth_without_air.md), about how greenhouse gases work, and an Earth that can freeze. Or do you want to do something about the warming? In [JQuanta Energy](https://jquanta.dev/energy/), you find out what a heat pump, a wind farm and a battery can do.
