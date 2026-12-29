"""Makes the roads of the hurricanes, and the pressure high in the air around some of them:
exercises/src/main/resources/data/atlantic/hurdat2 and .../era5.

    pip install numpy numcodecs
    python3 tools/hurricanes.py

The roads are from HURDAT2 of the National Hurricane Center, in the public domain. The pressure is from ERA5 of the Copernicus
Climate Change Service, CC BY 4.0, in the copy that Google keeps with one number for every 1.5 degrees.
"""
import concurrent.futures
import csv
import datetime
import pathlib
import urllib.request

import numcodecs
import numpy as np

HERE = pathlib.Path(__file__).parent
DATA = HERE.parent / "exercises/src/main/resources/data/atlantic"
TRACKS = "https://raw.githubusercontent.com/datasets/atlantic-hurricanes/main/data/"
ERA5 = ("https://storage.googleapis.com/gcp-public-data-arco-era5/ar/"
        "1959-2022-6h-240x121_equiangular_with_poles_conservative.zarr/")
FIRST_YEAR = 1950
STEP = datetime.timedelta(hours=6)
# The storms with the pressure around them. Katrina gets a larger map
STORMS = """Isabel 2003, Katrina 2005, Wilma 2005, Ike 2008, Irene 2011, Sandy 2012, Joaquin 2015, Matthew 2016, Harvey 2017,
Irma 2017, Maria 2017, Florence 2018, Dorian 2019, Laura 2020, Ida 2021"""
BIG = ("Katrina", 2005)
LEVEL = 8  # of 13 levels in the file: 600 hPa


def load(address):
    file = HERE / ".cache" / address.split("//")[1].replace("/", "_")
    if not file.exists():
        file.parent.mkdir(exist_ok=True)
        file.write_bytes(urllib.request.urlopen(address, timeout=120).read())
    return file


def tracks():
    names = {row["storm_id"]: (row["name"].capitalize(), int(row["year"]))
             for row in csv.DictReader(open(load(TRACKS + "storms.csv")))}
    storms = {}
    for row in csv.DictReader(open(load(TRACKS + "track.csv"))):
        name, year = names[row["storm_id"]]
        time = datetime.datetime.fromisoformat(row["datetime"].rstrip("Z"))
        if year >= FIRST_YEAR and time.hour % 6 == 0 and time.minute == 0:
            storms.setdefault(row["storm_id"], (name, year, []))[2].append(
                (time, float(row["latitude"]), float(row["longitude"]), int(row["max_wind_kt"] or 0),
                 row["status"] in ("TS", "HU")))
    return list(storms.values())


def number(value):
    return f"{value:.1f}".removesuffix(".0")


def write_tracks(storms):
    folder = DATA / "hurdat2"
    folder.mkdir(parents=True, exist_ok=True)
    with open(folder / "hurricanes.csv", "w") as out:
        out.write(f"# All tropical storms and hurricanes of the Atlantic Ocean from {FIRST_YEAR} to 2025. From HURDAT2: see SOURCE.md.\n"
                  "# storm, name, year, time of the first line in UTC. Then a line for every 6 hours:\n"
                  "# latitude, longitude, strongest wind in knots, and a t if it is a tropical storm or a hurricane.\n")
        for name, year, fixes in storms:
            if not any(fix[4] for fix in fixes):
                continue
            out.write(f"storm, {name}, {year}, {fixes[0][0]:%Y-%m-%dT%H:%M}\n")
            for i, (time, latitude, longitude, wind, tropical) in enumerate(fixes):
                assert time == fixes[0][0] + i * STEP, (name, year, time)
                out.write(f"{number(latitude)}, {number(longitude)}, {wind}{', t' if tropical else ''}\n")


def heights(times):
    """The height of 600 hPa over the whole Earth at every time, as an array of longitude and latitude."""
    first = datetime.datetime(1959, 1, 2)  # the first time in the file
    index = {time: (time - first) // STEP for time in times}

    def chunk(number):
        raw = numcodecs.Blosc().decode(load(f"{ERA5}geopotential/{number}.0.0.0").read_bytes())
        return number, np.frombuffer(raw, "<f4").reshape(8, 13, 240, 121)[:, LEVEL] / 9.80665

    with concurrent.futures.ThreadPoolExecutor(8) as pool:
        chunks = dict(pool.map(chunk, sorted({i // 8 for i in index.values()})))
    return {time: chunks[i // 8][i % 8] for time, i in index.items()}


def write_fields(storms):
    wanted = [(name, int(year)) for name, year in (text.split() for text in STORMS.split(","))]
    moments = [(name, year, fixes[i]) for name, year, fixes in storms if (name, year) in wanted
               for i in range(2, len(fixes) - 4) if fixes[i][4] and 15 <= fixes[i][1] <= 45]
    fields = heights({fix[0] for _, _, fix in moments})
    folder = DATA / "era5"
    folder.mkdir(parents=True, exist_ok=True)
    with open(folder / "heights.csv", "w") as out:
        out.write("# How many meters you climb until the pressure is 600 hPa, around 15 hurricanes. From ERA5: see SOURCE.md.\n"
                  "# field, time in UTC, north, west, step in degrees, storm. Then a line for each row, from north to south.\n")
        for name, year, (time, latitude, longitude, _, _) in moments:
            half = 10 if (name, year) == BIG else 6
            row = round((latitude + 90) / 1.5)
            column = round(longitude / 1.5)
            field = fields[time]
            out.write(f"field, {time:%Y-%m-%dT%H:%M}, {(row + half) * 1.5 - 90}, {(column - half) * 1.5}, 1.5, {name}\n")
            for j in range(row + half, row - half - 1, -1):
                out.write(", ".join(f"{field[i % 240, j]:.0f}" for i in range(column - half, column + half + 1)) + "\n")
    print(len(moments), "fields")


if __name__ == "__main__":
    all_storms = tracks()
    write_tracks(all_storms)
    write_fields(all_storms)
