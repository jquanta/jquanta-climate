# The year without a summer

**In April 1815, a volcano erupted in Indonesia. In June 1816, it snowed in the state of New York. Can one volcano do that? And why did it take a year?**

![A volcano blows gas high into the sky. It spreads out as a thin haze that stops a part of the sunlight. Below it are the land and the sea](tambora.svg)

On 10 April 1815, Mount Tambora exploded. The mountain lost more than a kilometer of its height, and tens of thousands of people died.

A year later and on the other side of the world, the summer didn't come. In June 1816, snow fell in Albany, in the state of New York. In Europe it rained and rained, harvests failed, and people went hungry. Near Geneva, a group of friends had to stay inside because of the rain, and they made up ghost stories. One of them was Mary Shelley. Her story became *Frankenstein*.

- **Level:** 3, from about 17 years old. Steps 1 and 2 also work from about 13, and steps 3 and 4 from about 15
- **The Earth:** radiation, energy balance, heat capacity, and why the sea makes everything slow
- **Java:** records, a simulation, and one method for three planets
- **You get:** an empty file. You design the program yourself

Do [An Earth without air](../2_an_earth_without_air/an_earth_without_air.md) first. This is the same Earth, and you use the same `Heat` from the library of [JQuanta Physics](https://jquanta.dev/physics/).

## What a volcano does

You may think of dark clouds of ash, but ash falls down quickly. The gas *sulfur dioxide* is what counts. Tambora blew about 60 million tons of it into the air, much of it higher than the clouds. There, it turned into tiny droplets. It never rains that high up, so the droplets stayed for a long time. They made a thin haze around the whole Earth, and it sent a part of the sunlight back into space.

When the haze was at its thickest, the Earth got about **5 W less** on every square meter, on average.

**Guess first:** it snowed in June. How much colder did the whole Earth get, on average over the year: **half a degree**, **3 degrees** or **10 degrees**?

## Step 1: is 5 watts a lot?

The Earth gets 1,361 W/m² from the Sun. Spread over the whole ball, day and night, that is a quarter: 340 W/m². And 29.4% of that is reflected.

1. How much does the Earth take in? Which part of it did the haze take away?
2. Normally, the Earth reflects 29.4%. How much is it with the haze?
3. In [An Earth without air](../2_an_earth_without_air/an_earth_without_air.md), you calculated the temperature at which the Earth loses as much as it gets, with a blanket of 0.78. How much colder is it with 5 W less?

<details>
<summary>The answer</summary>

1. 240 W/m², and the haze took 2.1% of that.
2. 30.9%, so only 1.5% of the sunlight more.
3. 14.0 °C instead of 15.5 °C. So 1.5 degrees colder.

</details>

## Step 2: the Earth makes it worse

A colder Earth changes. There is more ice, so it reflects more. And there is less water vapor in the air, so the blanket gets thinner. Scientists put all of that into one number, from big climate models:

**For every degree that the Earth gets colder, it loses 1.13 W/m² less.**

It gets colder until that makes up for the 5 W. How many degrees is that?

<details>
<summary>The answer</summary>

5 ÷ 1.13 = 4.4 degrees colder. That is close to an ice age!

But after Tambora, the whole Earth was only about **half a degree** colder: scientists say 0.4 to 0.7. So our answer is about 8 times too large. What did we forget?

</details>

## Step 3: the haze goes away

We forgot time. First, the gas has to turn into droplets. Then, the droplets slowly fall down:

**haze = e^(−time ÷ 1 year) − e^(−time ÷ 35 days)**

Multiply it by a number, so that it is 5 W/m² at its thickest. When is that? And how much is left after 1, 2, 3 and 4 years? Draw it in a [chart](https://jquanta.dev/physics/exercises/docs/drawing_a_chart.html).

<details>
<summary>The answer</summary>

It is at its thickest after 91 days, in July 1815.

| After | Sunlight taken away |
|---|---|
| 1 year | 2.6 W/m² |
| 2 years | 1.0 W/m² |
| 3 years | 0.4 W/m² |
| 4 years | 0.1 W/m² |

![The haze takes away 5 watts after three months, and then fades to almost nothing in five years](haze_chart.png)

So in the summer of 1816, more than half of the haze was already gone. But that was the summer that didn't come!

</details>

## Step 4: an Earth with only air

Now simulate, in steps of one day, for 10 years. Above every square meter of ground, there are 10,000 kg of air. In every step:

- the haze takes away energy,
- but the Earth also loses less: 1.13 W for every degree that it is colder,
- and what is left cools the air. `Heat.warming` tells you how much.

You only need the *difference* with a normal year, so begin at 0. When is it the coldest, and how cold?

<details>
<summary>Hint</summary>

```java
record Climate(Duration time,
               TemperatureDifference surface,
               TemperatureDifference deep) { }

record Planet(Mass surface, Material material, Mass deep) {

    Climate next(Climate now) {
        // Return the climate of the next day
    }
}
```

You need `deep` only in step 5.

</details>

<details>
<summary>The answer</summary>

3.4 degrees colder, after 0.6 years: at the end of 1815. That is much too cold, and much too early. In the summer of 1816, it would already be getting warmer.

</details>

## Step 5: an Earth with a sea

Most of the Earth is sea. And it takes a lot of energy to warm up water, or to cool it down.

1. Replace the air by the top of the sea: 55,000 kg of water for every square meter. That is 55 meters deep. When is it the coldest now?
2. Below that is the deep sea. Give it 800,000 kg of water. When the top is colder than the deep sea, it gets 0.73 W from below, for every degree of difference. What changes?

<details>
<summary>The answer</summary>

| | Coldest | After |
|---|---|---|
| Only air | −3.4 °C | 0.6 years |
| With the top of the sea | −0.62 °C | 2.3 years |
| **With the deep sea too** | **−0.55 °C** | **1.9 years** |

And that is right between the 0.4 and 0.7 degrees that scientists found!

![Only air: a deep dip of 3.4 degrees in the first year. With the sea: a dip of about 0.6 degrees that lasts for years](tambora_chart.png)

The sea did two things. It made the cold much smaller, because the haze was gone before the sea could cool down. And it made the cold *late*, and long.

</details>

## Step 6: summer after summer

Take the average of June, July and August in your last simulation, for every year from 1815 to 1820. Compare it with a study of the northern half of the Earth.

Then look at the end, after 10 years. Is everything normal again?

<details>
<summary>The answer</summary>

| Summer | Your program | The study |
|---|---|---|
| 1815 | −0.14 °C | |
| **1816** | **−0.51 °C** | **−0.51 °C** |
| 1817 | −0.54 °C | −0.44 °C |
| 1818 | −0.48 °C | −0.29 °C |
| 1819 | −0.39 °C | |
| 1820 | −0.31 °C | |

1816 fits exactly, but that is also luck. The study is about the northern half of the Earth, where most of the land is. Land has no sea below it, so it gets warm again earlier. That can explain why the study goes back to normal faster than your program.

After 10 years, the surface is still 0.10 degrees too cold, and the deep sea 0.02. One volcano, and the sea still remembers it.

</details>

But half a degree doesn't sound like snow in June.

<details>
<summary>How can that be?</summary>

It's an *average*, over the whole Earth and the whole season. Some places had a normal summer, and others had a terrible one. In Geneva, the afternoons were 3.8 degrees colder than normal. And it's not the average that kills a harvest, but one night of frost in the wrong week. When the average goes down a little, such nights come more often.

</details>

## How sure is this?

- **Measured:** the sunlight, and the temperatures in Geneva.
- **From scientists:** the sulfur, the 5 W/m², the one year in which the haze fades, and the numbers for the sea. Those are averages of big climate models, and the models don't agree completely. For the heat that the deep sea can hold, they differ by about 60%.

**Left out:**

- Winds, clouds, seasons, and the difference between land and sea.
- Another large eruption around 1808. Nobody knows for sure where that was. The Earth was perhaps still a bit cold from that one when Tambora erupted.

So your program can tell you something about the whole Earth, to about 0.2 degrees. It can tell you nothing about New York.

## Extra challenges

**Half as big.** Pinatubo, in 1991, took away about half as much sunlight. How much colder did it get? Compare it with what was measured.

<details>
<summary>The answer</summary>

**0.28 degrees** colder, so half as much as Tambora. In [the measurements](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/world/igcc/years.csv), 1992 was 0.20 degrees colder than 1991. That's close. But single years also jump by chance.

</details>

**A volcano every year.** Let a Tambora erupt every year. Where does it end? Compare it with step 2.

<details>
<summary>The answer</summary>

After 10 years, it's 3.2 degrees colder, and after 50 years 3.8. It goes on, but slowly, because the deep sea has to cool down as well. In the end, it's 5.7 degrees.

That's more than the 4.4 degrees of step 2. The haze of last year is still there when the next one comes. Together, they take away 6.4 watts on average, and not 5.

</details>

**Make a volcano?** Some people want to spray sulfur high in the air on purpose, to cool the Earth. What happens in your program if they keep a haze of 5 W/m² in the air for 50 years, and then suddenly stop?

<details>
<summary>The answer</summary>

After 50 years, the Earth is 3.0 degrees colder than without the haze. Then they stop, and the haze is gone in a few years. Ten years later, only 0.6 degrees of the cold is left.

So it gets 2.4 degrees warmer in 10 years. That is about 9 times as fast as the Earth gets warmer now, and that is already fast for plants, animals and farmers. So whoever begins with it, can't just stop. And spraying doesn't take away any CO₂.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The sulfur, the 5 W/m², Pinatubo and Geneva:** C. C. Raible and others, [Tambora 1815 as a test case for high impact volcanic eruptions](https://climate.envsci.rutgers.edu/pdf/RaibleTambora_wcc407.pdf), 2016.
- **How the haze forms and fades:** the [IPCC](https://archive.ipcc.ch/publications_and_data/ar4/wg1/en/ch2s2-7-2.html), 2007: 35 days, and 12 to 14 months.
- **The numbers of the climate and the sea:** O. Geoffroy and others, *Transient Climate Response in a Two-Layer Energy-Balance Model*, Journal of Climate, 2013, as listed in [this article](https://arxiv.org/pdf/2411.10768). We wrote the heat that the sea can hold as kilograms of water.
- **0.4 to 0.7 degrees, the snow, the eruption of 1808 and Frankenstein:** [Year Without a Summer](https://en.wikipedia.org/wiki/Year_Without_a_Summer) on Wikipedia.
- **The mountain, and the summers of 1816 to 1818:** [1815 eruption of Mount Tambora](https://en.wikipedia.org/wiki/1815_eruption_of_Mount_Tambora) on Wikipedia, after Briffa and others.
- **The temperature of 1991 and 1992, and how fast the Earth gets warmer now:** [Indicators of Global Climate Change 2025](https://essd.copernicus.org/articles/18/3889/2026/): 0.27 degrees in ten years.

**Next:** [When does the rain from the Ardennes reach Maastricht?](../4_rain_to_maastricht/rain_to_maastricht.md), about the flood of 2021, and how early you could have known.
