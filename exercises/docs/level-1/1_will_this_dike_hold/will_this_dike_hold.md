# Will this dike hold?

**Behind a dike live thousands of people, lower than the sea. Then the weather forecast says: tonight comes a storm that you see once in 100 years. Do they have to leave?**

![A dike of 12.60 meters high. The sea comes to 4.40 meters, and a wave runs up the slope. How high does it come? Behind the dike is a house on low land](dike.svg)

At Westkapelle, in the Netherlands, there has been a dike for hundreds of years. The village lies right behind it. The top is 12.60 meters above the sea. Is that enough? Or is it far too much, and a waste of money?

- **Level:** 1, from about 13 years old
- **Earth:** storms at sea, waves, and what "once in 100 years" means
- **Java:** your own methods that use each other, a `while` loop, and a chance
- **You get:** a dike, and a table of the highest seas

## The science: the sea isn't flat

Wind that blows over the sea pushes the water toward the coast. There, it can't go any further, so it piles up. That is called a **storm surge**. If it comes at the same time as high tide, the sea can be meters higher than normal.

And on top of that high sea, there are waves.

All heights here are above **NAP**. Zero is about the average height of the sea.

**Guess first:** a sea that comes once in 100 years is 4.40 meters high. How high is a sea that comes once in 10,000 years: **a bit higher**, **twice as high** or **a hundred times as high**?

## Step 1: a pattern in the table

This is the table of the Dutch government for Vlissingen, close to our dike:

| Once in | The sea comes to |
|---|---|
| 1 year | 3.30 m |
| 10 years | 3.85 m |
| 100 years | 4.40 m |
| 1,000 years | 4.95 m |
| 10,000 years | 5.50 m |

1. Do you see the pattern? What happens every time the storm is ten times as rare?
2. Open `exercises/src/main/java/jquanta/climate/exercises/level1/WillThisDikeHold.java`, and finish the method `level`. Does it give the numbers of the table?
3. For a long time, the law said that this dike must be safe in a storm of once in **4,000** years. How high is the sea then?

<details>
<summary>Hint</summary>

`Math.log10(1000)` is 3: the number of zeros. It also works in between: `Math.log10(4000)` is 3.6. So you need 0.55 meters that many times:

```java
double zeros = Math.log10(onceInYears);
return ONCE_A_YEAR.add(TEN_TIMES_RARER.scaleBy(zeros));
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the height of the sea. To the right, every step is ten times as rare. The numbers of the table and our rule are on the same straight line, except for the seas that come more than once a year](surge_chart.png)

`surgeChart().show()` draws it, with all eleven numbers of the real table.

</details>

<details>
<summary>The answer</summary>

1. The sea comes **55 centimeters** higher, every time.
3. **5.28 m.**

So a sea of once in 10,000 years is only **a bit higher** than one of once in 100 years: 1.10 meters. The storm is a hundred times as rare, but the sea isn't a hundred times as high.

</details>

But wait. People have measured the sea there for less than 200 years. How can they know what happens once in 10,000 years? They can't. They make the line longer, just like you did.

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/climate/exercises/level1/WillThisDikeHoldTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the waves

A wave can't be higher than the water lets it. In shallow water it falls over, like the waves at the beach. So at our dike, the waves are **half as high as the water is deep**.

When a wave hits the dike, it runs up the slope. Dutch engineers used a simple rule for that, for a long time:

**height that it runs up = 8 × height of the wave × steepness**

Our dike goes up 1 meter in every 6 meters, so its steepness is 1/6.

1. Finish the method `waves`. `DIKE.depth(level)` tells you how deep the water is.
2. Finish the method `runUp`. The dike knows its own steepness: `DIKE.outerSlope()`.
3. How high are the waves in the storm of once in 100 years? And how far do they run up?

<details>
<summary>Hint</summary>

`length.scaleBy(0.5)` takes half of a length.

</details>

<details>
<summary>The answer</summary>

The water is 8 meters deep at the foot of the dike. So the waves are **4.00 meters** high, and they run up **5.33 meters**. That's more than the sea itself!

</details>

## Step 3: does it hold?

1. Finish the method `highest`: the highest place that gets wet. Use the methods that you have already.
2. Finish the method `left`: how much of the dike is left above that?
3. Make a table for a storm of once in 1, 10, 100, 1,000 and 10,000 years. Does the dike hold?

<details>
<summary>The answer</summary>

| Once in | The sea | Waves | Wet up to | Left |
|---|---|---|---|---|
| 1 year | 3.30 m | 3.45 m | 7.90 m | 4.70 m |
| 10 years | 3.85 m | 3.72 m | 8.82 m | 3.78 m |
| 100 years | 4.40 m | 4.00 m | 9.73 m | **2.87 m** |
| 1,000 years | 4.95 m | 4.28 m | 10.65 m | 1.95 m |
| 10,000 years | 5.50 m | 4.55 m | 11.57 m | 1.03 m |

It holds, in all five storms. The people can sleep tonight.

And look at the last column. The sea gets 0.55 meters higher, but you lose 0.92 meters of the dike. A higher sea also brings higher waves.

</details>

## Step 4: once in 100 years

"Once in 100 years? Then I will never see it." Is that true? Suppose you live there for 80 years.

Every year, the chance is 1 in 100. A `Probability` can calculate the chance that it happens at least once: `atLeastOnce(years)`. Finish the method `chanceInLife`. What is it for a storm of once in 100, 1,000 and 10,000 years?

<details>
<summary>Hint</summary>

```java
return new Probability(1 / onceInYears).atLeastOnce(years);
```

</details>

<details>
<summary>The answer</summary>

| Once in | The chance in 80 years |
|---|---|
| 100 years | **55.2%** |
| 1,000 years | 7.7% |
| 10,000 years | 0.8% |

So you will more likely see it than not! And if it came last year, it can come again this year. A storm doesn't know when the last one was.

</details>

Now you understand why a dike must hold in a storm that sounds impossible.

## Step 5: a higher sea

The sea is rising, because the Earth gets warmer. The Dutch weather institute KNMI expects 26 to 124 centimeters more at the coast in 2100. It depends a lot on what people do.

1. Suppose the sea is 55 centimeters higher. The water of 4.40 meters came once in 100 years. How often does it come now? Think first, and look at step 1 again.
2. And with 1 meter more? Finish the method `onceInYears`, the other way around from `level`.
3. With 1 meter more, how much is left of the dike in the storm of once in 10,000 years?
4. Finish the method `firstDrop`. How much can the sea rise, until that storm comes over the top?

<details>
<summary>Hint: the other way around</summary>

How many times does 55 centimeters fit in what is above 3.30 meters? That is the number of zeros. `Math.pow(10, zeros)` makes the years again.

</details>

<details>
<summary>Hint: the first drop</summary>

```java
Length rise = Length.ZERO;
while (left(level(10_000).add(rise)).si > 0) {
    // Let the sea rise by 1 centimeter
}
return rise;
```

</details>

<details>
<summary>The answer</summary>

1. **Once in 10 years.** Half a meter of sea makes every storm ten times as frequent.
2. Once in **1.5 years**. It becomes almost normal.
3. **−0.63 m.** The waves come over the top.
4. **0.62 m.** For every meter that the sea rises, this dike needs 1.67 meters, because of the higher waves.

</details>

## Step 6: can the sea push it away?

Water is heavy, and in the storm it's 8 meters deep. Could the sea push the whole dike away? `DIKE.pushOnOneMeter(level)` tells you how hard the sea pushes against 1 meter of the dike. `DIKE.neededToSlide()` tells you how hard you must push to move it.

<details>
<summary>The answer</summary>

The sea pushes with 322,000 N against every meter. That's the weight of **33 tons**, or five elephants. But one meter of this dike weighs 2,398 tons. You need to push **37 times** as hard to move it.

</details>

So why is a dike so thick? Not to be heavy. The long slope tires the waves out. And a thick dike keeps the water from finding a way under it or through it.

Most dikes that broke in 1953 weren't pushed over. The water ran over the top, and washed away the clay on the *other* side. Then the dike fell apart from behind.

## What it means for people

In that night of 1953, the sea at Vlissingen came to 4.55 meters. With our rule, that's once in 187 years. Many dikes in the southwest were too low and too weak. An engineer, Johan van Veen, had warned about it for years. In the Netherlands, 1,836 people died.

After that, the country chose a number for every dike: how rare must a storm be, before it may go wrong? Since 2017, the law asks a better question: how large is the chance that the land behind the dike is flooded? A dike can also break in another way than in this exercise.

A higher dike costs more, and needs more space. Sometimes, houses have to go. So the question isn't only "will it hold?", but also: how safe is safe enough, and who pays?

What happens if there are no dikes at all? You find out in [Which part of the Netherlands is below the storm?](../../level-2/2_below_the_storm/below_the_storm.md), with a map of the whole country.

## How sure is this?

This is an exercise, and not a test of the real dike. The people who look after it use far better programs.

- **Exact:** the chance to see a storm in 80 years, if you know how rare it is.
- **From real sources:** the table, the height of the dike, the rule for the waves, and what KNMI expects.
- **Our choice:** a slope of 1 in 6. The real one is between 1 in 4.4 and 1 in 6.6. Also the bottom of the sea at 3.60 meters below NAP, the thickness of the dike, and the sand and clay in it.
- **An old rule:** the rule of 8. Out of 100 waves, 2 come even higher. New formulas also look at how long the waves are, and at a flat piece halfway up the slope.

**Left out:**

- Water that seeps under the dike, ships that hit it, and rabbits that dig in it.
- What engineers did in 2008 to make the dike stronger.

With a newer formula, the waves can come some meters higher or lower. So this can't tell you if the real dike is high enough. It does show why a slightly higher sea is worse than it sounds.

## Extra challenges

**A steeper dike.** It needs less clay. Make one with a slope of 1 in 3, with `new Dike(...)`. How far do the waves run up in the storm of once in 100 years? Does it hold?

<details>
<summary>The answer</summary>

10.67 meters, twice as far. Together with the sea, that's 15.07 meters, so it doesn't hold.

</details>

**How high is high enough?** Which height does the dike need, if the sea is 1 meter higher and it must still hold once in 10,000 years?

<details>
<summary>The answer</summary>

13.23 meters. That is 63 centimeters more than now.

</details>

**A house for 30 years.** You buy a house behind a dike that holds a storm of once in 250 years, and nothing worse. What is the chance that such a storm comes while you live there?

<details>
<summary>The answer</summary>

11.3%, or about 1 in 9.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The table, and the highest sea:** Rijkswaterstaat, [Kenmerkende waarden kustwateren en grote rivieren](https://open.rijkswaterstaat.nl/publish/pages/31053/kenmerkende_waarden_kustwateren_en_grote_rivieren.pdf), table 6.1, and its [report about the storms of January 2022](https://open.rijkswaterstaat.nl/publish/pages/182216/stormvloedrapport_99_van_29_tm_31_januari_2022.pdf), both in Dutch.
- **The dike, the 4,000 years, and waves that are half as high as the water is deep:** the [plan to make the dike of Westkapelle stronger](https://acpt.deltaexpertise.hz.nl/images/4/4f/Kustversterkingsplan_Westkapelse_Zeedijk.pdf), in Dutch.
- **The law since 2017:** the [Dutch Water Act](https://wetten.overheid.nl/BWBR0025458/2023-07-01), with a number for every piece of dike in annex II. In 2024, it became a part of a larger law. In Dutch.
- **The rule of 8:** formula 7 in the [Technical report wave run-up and wave overtopping at dikes](https://repository.tudelft.nl/record/uuid:d3cb82f1-8e0b-4d85-ae06-542651472f49), 2002.
- **The rising sea:** the [KNMI'23 climate scenarios](https://klimaatadaptatienederland.nl/kennisdossiers/overstroming/neemt-kans-overstroming-toe/zeespiegelstijging), in Dutch.
- **The storm of 1953:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl/water/waterbeheer/bescherming-tegen-het-water/watersnoodramp-1953), in Dutch, and the [Canon of the Netherlands](https://www.canonvannederland.nl/en/watersnood), about Johan van Veen. How the dikes broke: [Overtopping resistant dikes](https://marinespecies.org/traits/wiki/Overtopping_resistant_dikes).

**Next:** [Where is the hurricane headed next?](../../level-2/1_where_is_the_hurricane_headed/where_is_the_hurricane_headed.md), about a storm that you can see coming.
