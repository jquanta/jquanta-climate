"""Makes the data for the exercise about the tide, in three files in exercises/src/main/resources/data/netherlands/rijkswaterstaat:

- sea_vlissingen_december_2023.csv: the sea at Vlissingen, every ten minutes in December 2023
- sea_vlissingen_february_1953.csv: the same place, every hour around the flood of 1 February 1953
- high_tides_vlissingen_2026.csv: all high tides of 2026, as Rijkswaterstaat calculated them

    python3 tools/tides.py

It downloads about 25 MB, and it needs about a minute. You need Python 3.9 or newer, and nothing else.
"""
import datetime
import json
import pathlib
import urllib.request

DATA = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/netherlands/rijkswaterstaat"
SERVICE = "https://ddapi20-waterwebservices.rijkswaterstaat.nl/ONLINEWAARNEMINGENSERVICES/OphalenWaarnemingen"
WINTER = datetime.timezone(datetime.timedelta(hours=1))
TEN_MINUTES, HOUR = datetime.timedelta(minutes=10), datetime.timedelta(hours=1)


def series(begin, end):
    """All series of the height of the sea in this period: measured or tide, checked or not, and the height for every time."""
    body = {"Locatie": {"Code": "vlissingen"},
            "AquoPlusWaarnemingMetadata": {"AquoMetadata": {"Grootheid": {"Code": "WATHTE"}}},
            "Periode": {"Begindatumtijd": begin + "T00:00:00.000+01:00", "Einddatumtijd": end + "T00:00:00.000+01:00"}}
    headers = {"User-Agent": "education-exercise-builder/1.0", "Content-Type": "application/json"}
    with urllib.request.urlopen(urllib.request.Request(SERVICE, json.dumps(body).encode(), headers)) as answer:
        found = json.loads(answer.read().decode("utf-8"))["WaarnemingenLijst"]
    result = []
    for one in found:
        values = one["MetingenLijst"]
        heights = {datetime.datetime.fromisoformat(value["Tijdstip"]).astimezone(WINTER).replace(tzinfo=None):
                   round(value["Meetwaarde"]["Waarde_Numeriek"]) for value in values}
        checked = all(value["WaarnemingMetadata"]["Statuswaarde"] == "Gecontroleerd" for value in values)
        result.append((one["AquoMetadata"]["ProcesType"], checked, heights))
    return result


def step(heights):
    times = sorted(heights)
    return times[1] - times[0]


def pick(found, kind, distance):
    """The series of this kind, with this time between two heights, without gaps."""
    checked, heights = next((checked, heights) for name, checked, heights in found
                            if name == kind and step(heights) == distance)
    times = sorted(heights)
    assert all(b - a == distance for a, b in zip(times, times[1:])), "There is a gap"
    print(kind, distance, len(heights), "heights,", "checked" if checked else "not checked")
    return heights


def write(name, title, times, measured, tide):
    lines = [f"# The sea at Vlissingen, {title}, by Rijkswaterstaat: see SOURCE.md.",
             "# On every line: the time in winter in the Netherlands, how high the sea was, "
             "and how high the tide alone would make it.",
             "# Both are above NAP: about the average height of the sea.",
             "time, measured (cm), tide (cm)"]
    lines += [f"{time:%Y-%m-%dT%H:%M}, {measured[time]}, {tide[time]}" for time in times]
    file = DATA / name
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, file.stat().st_size, "bytes")


def december():
    found = series("2023-12-01", "2024-01-01")
    measured, tide = pick(found, "meting", TEN_MINUTES), pick(found, "astronomisch", TEN_MINUTES)
    times = [time for time in sorted(measured) if time.year == 2023]
    write("sea_vlissingen_december_2023.csv", "every ten minutes in December 2023", times, measured, tide)


def flood():
    found = series("1953-01-15", "1953-02-15")
    measured, tide = pick(found, "meting", HOUR), pick(found, "astronomisch", TEN_MINUTES)
    # The hourly heights were not checked. Every third hour is also in a series that was
    checked = pick(found, "meting", 3 * HOUR)
    both = [time for time in measured if time in checked]
    print(len(both), "hours are in both series,", sum(measured[time] != checked[time] for time in both), "of them are different")
    write("sea_vlissingen_february_1953.csv", "every hour from 25 January to 5 February 1953", sorted(measured), measured, tide)


def year():
    """The highest moment of every top in the tide: higher than all other moments in the three hours before and after it."""
    tide = {}
    months = [datetime.date(2025, 12, 1)] + [datetime.date(2026, month, 1) for month in range(1, 13)] + [
        datetime.date(2027, 1, 1), datetime.date(2027, 1, 3)]
    for begin, end in zip(months, months[1:]):
        tide.update(pick(series(begin.isoformat(), end.isoformat()), "astronomisch", TEN_MINUTES))
    times = sorted(tide)
    highs = [time for i, time in enumerate(times) if time.year == 2026
             and tide[time] == max(tide[other] for other in times[i - 18:i + 19])
             and tide[time] > max(tide[other] for other in times[i - 18:i])]
    lines = ["# All high tides at Vlissingen in 2026, as Rijkswaterstaat calculated them: see SOURCE.md.",
             "# On every line: the time in winter in the Netherlands, also in summer, and the height in centimeters above NAP."]
    lines += [f"{time:%Y-%m-%dT%H:%M}, {tide[time]}" for time in highs]
    file = DATA / "high_tides_vlissingen_2026.csv"
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(file.name, len(highs), "high tides,", file.stat().st_size, "bytes")


def main():
    december()
    flood()
    year()


if __name__ == "__main__":
    main()
