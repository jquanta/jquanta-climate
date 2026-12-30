# When is it high tide tomorrow?

**A device in the harbor of Vlissingen wrote down the height of the sea, every ten minutes, for a month. Can you find the Moon in those numbers, and tell when it is high tide tomorrow?**

![The Earth, seen from above the North Pole, with a bulge of water on the side of the Moon and one on the other side. One day later, the Moon has moved on, and the Earth has to turn 50 minutes more to catch up with it](moon_moves_on.svg)

You put your towel on the beach, and an hour later it is wet. The sea comes and goes, twice a day. A fisher wants to know when. The captain of a large ship too, and everybody who looks after a dike.

You can look it up. But somebody had to calculate it first. How do they do that, for a sea that never stands still? You only need a list of heights, and two waves.

- **Level:** 2, from about 15 years old
- **The Earth:** the tide, the Moon and the Sun, and what a storm adds
- **Java:** records, lists, dates and times, and finding a wave in real numbers
- **You get:** 4,464 heights of the sea in December 2023, and 288 from the days around the flood of 1953

It helps to do [Will this dike hold?](../../level-1/1_will_this_dike_hold/will_this_dike_hold.md) first. There, you find out how rare a high sea is. And you need to know what a cosine is.

## The tide: two bulges of water

The Moon pulls at the Earth, and at the water in the sea. It pulls the hardest at the side that is close to it. So there, the water gets a bulge. On the far side, the Moon pulls the least, and there is a second bulge.

The Earth turns around under these bulges once a day. So you meet two of them: two high tides a day, and two low tides in between.

But the Moon doesn't wait. It goes around the Earth in about a month, the same way as the Earth turns. After one full turn, the Moon is a bit further, and the Earth needs about 50 minutes more to catch up. From Moon to Moon takes 24 hours and 50 minutes.

Heights are in centimeters above NAP: that is about the average height of the sea. All times are winter time. The first line of the file says that the heights are in centimeters, and your program reads the unit from there. Are you curious how? See [JQuanta Units](https://jquanta.dev/docs/jquanta_units.html).

**Guess first:** today, it is high tide at noon. What is the sea like in exactly a week, at noon: **high tide again**, **low tide** or **halfway**?

## Step 1: find the high tides

Open `exercises/src/main/java/jquanta/climate/exercises/level2/HighTideTomorrow.java` and run it. You see the first three days. How many high tides do you count?

A high tide is a moment that is higher than its neighbors. For a computer, that is easy to check:

1. Finish the method `highTides`. Look at every moment, and at this many neighbors before it and after it. Is none of them higher? Then it is a high tide. If the sea stays at the top for a while, take only the first moment.
2. How many high tides do you find in [`DECEMBER`](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/netherlands/rijkswaterstaat/sea_vlissingen_december_2023.csv) with 1 neighbor on each side? And with 6 neighbors, one hour? And with 18?
3. The answers are not the same. Which high tides are wrong? Print them, and look at their heights.

<details>
<summary>Hint</summary>

```java
List<SeaLevel> highs = new ArrayList<>();
for (int i = neighbors; i < levels.size() - neighbors; i++) {
    boolean highest = true;
    double height = levels.get(i).measured().si;
    for (int away = 1; away <= neighbors; away++) {
        if (levels.get(i - away).measured().si >= height
                || levels.get(i + away).measured().si > height) {
            highest = false;
        }
    }
    if (highest) {
        highs.add(levels.get(i));
    }
}
return highs;
```

</details>

<details>
<summary>Hint: which ones are wrong?</summary>

```java
List<SeaLevel> wrong = new ArrayList<>(highTides(DECEMBER, 1));
wrong.removeAll(highTides(DECEMBER, 18));
wrong.forEach(level -> print("Not a high tide", level));
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the first three days of December 2023. The red line goes up and down six times, between about −200 and 220 centimeters](three_days.png)

</details>

<details>
<summary>The answer</summary>

With 1 neighbor, you find **64** high tides. With 6 or with 18, you find **60**.

| The wrong one | Height | What was it? |
|---|---|---|
| 20 December 14:00 | −127 cm | A small bump, close to low tide |
| 21 December 21:30 | 347 cm | A small bump in a storm, just before the real top |
| 22 December 3:50 | 2 cm | A small bump, close to low tide |
| 31 December 11:00 | −196 cm | A small bump, close to low tide |

The numbers are fine. The sea really has small bumps. It was our question that wasn't good enough: a high tide is higher than *everything* around it for some hours, not only for ten minutes.

That happens often with real data. It is tempting to throw away the numbers that look strange. First find out what they are. Often, you need a better question, and not other numbers.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/climate/exercises/level2/HighTideTomorrowTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the rhythm of the sea

From now on, use the high tides with 18 neighbors.

1. Finish the method `averageHours`. How many hours are there from one high tide to the next? You need only the first one, the last one, and how many there are.
2. Now you have your first forecast: tomorrow's high tide comes two high tides later. So take the one of today, and add that time twice. `minutesWrong(highs, 2)` tests this for the whole month. How good is it?
3. In a week, there are 14 high tides. How wrong is the forecast now?

<details>
<summary>Hint</summary>

Between 60 high tides, there are 59 gaps:

```java
return hoursBetween(highs.getFirst().time(), highs.getLast().time())
        / (highs.size() - 1);
```

</details>

<details>
<summary>The answer</summary>

**12.42 hours**, so 12 hours and 25 minutes. Two of them are 24 hours and 50 minutes: exactly from Moon to Moon. You found the Moon, and you never looked at the sky.

So if it is high tide at 12:00 today, it is high tide at about **12:50** tomorrow. In a week, it is almost 6 hours later. So at noon, it is about **low tide**.

| Forecast | Wrong on average | At most |
|---|---|---|
| Tomorrow | 13 minutes | 60 minutes |
| In a week | 40 minutes | 87 minutes |

Not bad for tomorrow. But something else is pushing the high tides forward and back.

</details>

## Step 3: a wave of the Moon

The rhythm tells you when, but not how high. So look for a whole wave: one that goes up and down once in `MOON` hours, 12.4206. Astronomers know that number very well.

How do you find a wave in 4,464 numbers? Hold a wave of your own next to them, and multiply. If the sea is high when your wave is high, and low when it is low, then all products are positive, and the sum gets large. If they have nothing to do with each other, the pluses and the minuses cancel. Do it with a cosine and with a sine, and you also know when the top comes.

To be fair, we cut the month in two. Your program **learns** from the days until 15 December at 18:30, in the list `LEARN`. Then you **test** it on the days that it has never seen, in `TEST`.

1. Finish the method `average`: the average height of the sea.
2. Finish the method `findWave`. Take the average from every height first. Multiply what is left by the cosine of `angle(time, hours)`, add everything up, divide by the number of heights, and take it twice. Then do the same with the sine.
3. Finish the method `predict`: the average, with all waves on top of it.
4. How high is the wave of the Moon? Show it next to the sea with `waveChart`.
5. Finish the method `averageMiss`: how many centimeters is a forecast wrong, on average? Don't let a plus and a minus cancel here. Then `print("Only the Moon", …)` shows it for both parts of the month.

<details>
<summary>Hint: the wave</summary>

```java
double average = average(levels);
double cosine = 0;
double sine = 0;
for (SeaLevel level : levels) {
    double above = cm(level.measured()) - average;
    double angle = angle(level.time(), hours);
    cosine += above * Math.cos(angle);
    sine += above * Math.sin(angle);
}
return new Wave(hours, 2 * cosine / levels.size(),
        2 * sine / levels.size());
```

Why twice? A cosine times itself is 1 at the top and at the bottom, and 0 in the middle. On average, that is one half.

</details>

<details>
<summary>Hint: use it</summary>

```java
double average = average(LEARN);
Wave moon = findWave(LEARN, MOON);
List<Wave> waves = List.of(moon);
waveChart("The Moon", 1, 4, average, waves).show();
print("Only the Moon",
        level -> predict(average, waves, level.time()));
```

</details>

<details>
<summary>What the chart should look like</summary>

![The first three days again, with a smooth blue wave on top of the red line. The tops come at almost the same time, but most of the red ones are higher, and they are sharper](moon.png)

</details>

<details>
<summary>The answer</summary>

The wave of the Moon is **170 centimeters** high, around an average of 17 centimeters. So the Moon alone makes a difference of 3.40 meters between high and low tide.

The forecast is 30 centimeters wrong on the days that it learned from, and 45 on the days to test. It's normal that the test is harder. That's why you should always ask: was this tested on something new?

</details>

## Step 4: the Sun pulls too

The Sun is much heavier than the Moon, but it is also much further away. So it pulls up a smaller wave. And the Sun keeps the time of our clocks: its wave comes back every 12 hours, in `SUN`.

1. Find the wave of the Sun, with the same method. How high is it?
2. Predict the sea with both waves. How wrong is it now?
3. Rijkswaterstaat, which looks after the water in the Netherlands, calculates the tide too. That's in `level.tide()`. How wrong are the experts?
4. Show `highTideChart`. It has only the high tides, for the whole month. When are the high tides of your two waves the highest, and when the lowest?

It was new Moon on 13 December, and full Moon on 27 December. Do you see it in the chart?

<details>
<summary>Hint</summary>

```java
Wave sun = findWave(LEARN, SUN);
List<Wave> both = List.of(moon, sun);
print("The Moon and the Sun",
        level -> predict(average, both, level.time()));
print("The experts", level -> cm(level.tide()));
highTideChart(highs, average, moon, sun).show();
```

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of the high tides of the month. The green line of the Moon and the Sun goes slowly up and down: it is low around 6 and 21 December, and high around 14 and 29 December. The red line of the real sea jumps around it, with a top of 348 centimeters on 21 December](high_tides.png)

The blue line of only the Moon isn't quite flat. The chart takes the moments when the *real* sea was at its highest, and the wave of the Moon isn't always at its top then.

</details>

<details>
<summary>The answer</summary>

The wave of the Sun is **31 centimeters** high.

| Forecast | Days to learn from | Days to test |
|---|---|---|
| Only the Moon | 30 cm wrong | 45 cm wrong |
| The Moon and the Sun | 24 cm wrong | 40 cm wrong |
| The experts | 19 cm wrong | 35 cm wrong |

With two waves, you are only 5 centimeters behind the experts, who use many more. And they are wrong too, because nobody can calculate the wind of next week.

The two waves have a different rhythm. Sometimes they are high together: that is **spring tide**. A week later, one is high when the other is low: **neap tide**. A whole round takes 14.8 days. That is why we learned from 14.8 days: exactly one round.

At spring tide, the Sun, the Earth and the Moon are in one line, so it comes with a new Moon and a full Moon. At Vlissingen, it is one or two days late: the water needs time.

</details>

## Step 5: tomorrow, for real

Now you can answer the question. Your waves never stop, so you can ask them for any day.

1. Finish the method `highTidesOn`. Go through the day in steps of ten minutes. A high tide is higher than ten minutes earlier, and not lower than ten minutes later.
2. When was it high tide on 25 December 2023? Your program has never seen that day. Compare it with the real sea: 0:20 and 12:30.
3. When is it high tide **tomorrow**? Then look it up at [Rijkswaterstaat](https://waterinfo.rws.nl/), in Dutch: choose Vlissingen. In summer, add one hour to your answer, for summer time.
4. [`EXPERTS`](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/netherlands/rijkswaterstaat/high_tides_vlissingen_2026.csv) has all high tides of 2026, as Rijkswaterstaat calculated them. `minutesWrong(EXPERTS, average, both)` compares them with yours. How far are you off, three years later?

<details>
<summary>Hint</summary>

```java
List<LocalDateTime> highs = new ArrayList<>();
for (int minute = 0; minute < 24 * 60; minute += 10) {
    LocalDateTime time = day.atStartOfDay().plusMinutes(minute);
    double now = predict(average, waves, time);
    double before = predict(average, waves, time.minusMinutes(10));
    double after = predict(average, waves, time.plusMinutes(10));
    if (now > before && now >= after) {
        highs.add(time);
    }
}
return highs;
```

`LocalDate.now().plusDays(1)` is tomorrow.

</details>

<details>
<summary>The answer</summary>

On 25 December 2023, your waves say **0:10 and 12:30**. The real sea was at its highest at 0:20 and 12:30.

For 30 December 2026, they say **6:30 and 19:00**. That is exactly what the experts say. But don't be too proud: that was a lucky day. For all 705 high tides of 2026, you are **26 minutes** wrong on average.

Still, think about it: two weeks of numbers from 2023 tell you the high tides of three years later, to half an hour. Nobody can do that for the rain.

</details>

## Step 6: what the Moon doesn't know

In the chart of step 4, one high tide stands out: 21 December. That was storm Pia. The wind pushed the water against the coast. How much higher the sea is than the tide, is called the **surge**.

1. Finish the method `surge`, with the tide of the experts.
2. Finish the method `highest`: the moment with the highest number. You decide which number: `highest(DECEMBER, level -> cm(surge(level)))` gives you the highest surge.
3. When was the sea the highest in the storm of 2023? And when was the surge the highest?
4. Now do the same for [`FLOOD`](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/netherlands/rijkswaterstaat/sea_vlissingen_february_1953.csv), the heights around 1 February 1953. That night, the dikes broke in more than 150 places, and 1,836 people died in the Netherlands. When was the surge the highest? Was it high tide?
5. What if the highest surge had come together with that high tide?

<details>
<summary>Hint</summary>

```java
print("Highest sea",
        highest(FLOOD, level -> cm(level.measured())));
print("Highest surge",
        highest(FLOOD, level -> cm(surge(level))));
LocalDate day = LocalDate.of(1953, 1, 31);
surgeChart("The flood of 1953", FLOOD, day).show();
```

</details>

<details>
<summary>What the charts should look like</summary>

![The storm of 21 December 2023. The surge climbs to 176 centimeters in the evening, close to high tide, and the sea comes to 348 centimeters](storm_2023.png)

![The flood of 1953. The surge is at its highest just before midnight, two hours after low tide. Four hours later it is high tide, and the sea comes to 453 centimeters](flood_1953.png)

</details>

<details>
<summary>The answer</summary>

| | Time | Sea | Tide | Surge |
|---|---|---|---|---|
| Highest surge in 2023 | 21 December 20:10 | 304 cm | 128 cm | 176 cm |
| Highest sea in 2023 | 21 December 21:50 | 348 cm | 178 cm | 170 cm |
| Highest surge in 1953 | 31 January 23:40 | 203 cm | −118 cm | **321 cm** |
| Highest sea in 1953 | 1 February 3:40 | 453 cm | 205 cm | 248 cm |

In 2023, it was neap tide. In 1953, it was spring tide, and the surge was much higher too. But at its worst moment, it was only two hours after *low* tide.

Together, they would make 321 + 205 = **526 centimeters**. That's 73 centimeters more than in the real flood.

Could that happen? Probably not quite. The tide and the surge change each other: scientists found that in the North Sea, the highest surge most often comes 3 to 5 hours *before* high tide. In 1953, it was 4 hours. So you can't just add them up. It is a good reason to be careful with a sum that looks so simple.

</details>

## What it means for people

The tide is one of the few things in nature that you can know years ahead. Harbors plan with it: a large ship comes in when the water is high. The surge is different. You only know it some days ahead, from the weather forecast.

People who look after the coast add the two, all winter long. In storm Pia, all six large storm barriers of the Netherlands closed. For one of them, the Maeslantkering near Rotterdam, it was the first time that it closed by itself because the sea was so high. In 1953, there were no barriers like that. The weather institute did warn, but at night the radio was silent, and many people were asleep when the water came.

## How sure is this?

Don't use your program for a walk on a sandbank or for a boat. Use the official tide table, and look at the weather.

- **From real sources:** the heights, the tide of the experts, the phases of the Moon, and the number 12.4206. Rijkswaterstaat has checked the heights of 2023.
- **Not checked:** the heights of 1953. We did a small check ourselves: 96 of those hours are also in another list, which has been checked. They are all the same.
- **Our choice:** only two waves, and two weeks to learn from.

**Left out:**

- **The weather.** On the days to test, that's most of what is still wrong. The experts have the same problem.
- **What happened between two measurements.** In 1953, there is only one height per hour. The official highest one is 455 centimeters, and your file says 453. Nobody made a mistake: the top came between two hours.
- **The shape of the sea.** The picture with two bulges is a simple one. In reality, there is land in the way. In the North Sea, the tide comes in as a long wave from the Atlantic Ocean. So it isn't high tide when the Moon is at its highest, and every harbor has its own time. Your program doesn't mind: it learns that time from the numbers.

So for the time of high tide, you are about half an hour wrong. For the height, you are 40 centimeters wrong on average, and in a storm much more.

## Extra challenges

**Is it worth it?** How many minutes are you wrong in 2026 if you leave out the Sun? What do you think?

<details>
<summary>The answer</summary>

Without the Sun, you are 34 minutes wrong, and with it 26.

</details>

**A third wave.** The sea at Vlissingen isn't a perfect wave: it rises faster than it falls. Add a wave of `MOON / 2` hours. Does it help?

<details>
<summary>The answer</summary>

A little. You are 23 centimeters wrong on the days to learn from, and 39 on the days to test. It was 24 and 40.

</details>

**One wave too many.** The Moon isn't always equally far away. That gives a small wave of 12.6583 hours. Add that one too. What happens, and why?

<details>
<summary>The answer</summary>

It gets much worse: 70 and 86 centimeters. The two rhythms, 12.42 and 12.66 hours, are almost the same. In two weeks, your program can't tell them apart, so it counts the same water twice. Only after almost 28 days, they are one whole wave apart. So you need more data, not a better formula.

</details>

**One height per hour.** Take only the heights of 40 minutes after every hour, as in 1953. How much lower are the high tides of December 2023 then?

<details>
<summary>The answer</summary>

3.1 centimeters lower on average, and 11 at most. So the 2 centimeters of 1953 are quite normal.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The heights of the sea, and the tide of the experts:** Rijkswaterstaat, [web service](https://rijkswaterstaatdata.nl/waterdata/), the place Vlissingen. The data are in the public domain. [What we changed](https://github.com/jquanta/jquanta-climate/blob/master/exercises/src/main/resources/data/netherlands/rijkswaterstaat/SOURCE.md) is next to the files.
- **The Moon, the 24 hours and 50 minutes, and spring tide:** NOAA, the American institute for the ocean: [the day of the Moon](https://oceanservice.noaa.gov/education/tutorial_tides/tides05_lunarday.html), and [spring and neap tides](https://oceanservice.noaa.gov/education/tutorial_tides/tides06_variations.html).
- **The rhythm of the waves:** 12.4206, 12 and 12.6583 hours come from [the list of waves of NOAA](https://tidesandcurrents.noaa.gov/harcon.html?id=8447435). For one harbor in America, it has 37 of them.
- **The phases of the Moon:** the [U.S. Naval Observatory](https://aa.usno.navy.mil/data/MoonPhases).
- **Storm Pia:** the [report](https://open.rws.nl/publish/pages/195559/stormvloedrapport_101_van_21_en_22_december_2023_storm_pia_.pdf) and the [news](https://www.rijkswaterstaat.nl/nieuws/archief/2023/12/storm-pia) of Rijkswaterstaat, and [NOS](https://nos.nl/l/2502459), all in Dutch.
- **The flood of 1953:** [Rijkswaterstaat](https://www.rijkswaterstaat.nl/water/waterbeheer/bescherming-tegen-het-water/watersnoodramp-1953) and [KNMI](https://www.knmi.nl/kennis-en-datacentrum/achtergrond/watersnoodramp-1953), both in Dutch.
- **The surge that comes before high tide:** [Horsburgh and Wilson, 2007](https://nora.nerc.ac.uk/id/eprint/2654/), measured at five places along the British coast.

**Next:** [Why does the Earth get warmer?](../../level-3/1_why_does_the_earth_get_warmer/why_does_the_earth_get_warmer.md), about the weather of 270 years. It is the first exercise of level 3.
