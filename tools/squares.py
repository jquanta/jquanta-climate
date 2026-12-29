"""The squares of 500 by 500 meters of Statistics Netherlands (CBS), with the residents, and the outlines of the provinces, for
netherlands_heights.py. Both have the license CC BY 4.0. This file only helps the other program: you don't run it yourself.
"""
import hashlib
import io
import pathlib
import sqlite3
import tempfile
import urllib.request
import zipfile

SQUARES = ("https://download.cbs.nl/vierkant/500/2026-cbs_vk500_2023_vol.zip",
           "ffed6fc6806d85bd75bbf90874d072d818818cfdc424598a38efa526f3fc31f0")
PROVINCES = ("https://service.pdok.nl/cbs/gebiedsindelingen/2023/wfs/v1_0?request=GetFeature&service=WFS&version=2.0.0"
             "&typeNames=gebiedsindelingen:provincie_gegeneraliseerd&outputFormat=application/json",
             "685ad0137c142edfce6a88507e2e553c1f6924a0ebdf19a8d794d83b30b3821e")
SIDE = 500


def download(source):
    address, sha_256 = source
    with urllib.request.urlopen(address) as answer:
        data = answer.read()
    if hashlib.sha256(data).hexdigest() != sha_256:
        raise SystemExit("This is another file than the one we used. Look at it first: " + address)
    return data


def residents(archive):
    """The residents of every square. The name of a square, such as E0320N3915, is its corner in the southwest."""
    with tempfile.TemporaryDirectory() as folder:
        file = pathlib.Path(folder) / "squares.gpkg"
        with zipfile.ZipFile(io.BytesIO(archive)) as content:
            file.write_bytes(content.read("cbs_vk500_2023_vol.gpkg"))
        database = sqlite3.connect(file)
        rows = database.execute("select crs28992res500m, aantal_inwoners from cbs_vk500_2023").fetchall()
        database.close()
    result = {}
    for name, people in rows:
        x, y = name[1:].split("N")
        # Fewer than five people is a secret, and the number is less than 0
        result[(int(x) * 100, int(y) * 100)] = max(people, 0)
    return result


def crossings(rings, y):
    """Where the line from west to east at this height goes in and out of an area."""
    found = []
    for ring in rings:
        for (x1, y1), (x2, y2) in zip(ring, ring[1:]):
            if (y1 > y) != (y2 > y):
                found.append((x2 - x1) * (y - y1) / (y2 - y1) + x1)
    return sorted(found)


def parts(rings, bounds):
    """How much of every square is in this area: from 0 to 100, for 10 by 10 places in it."""
    west, south, east, north = bounds
    result = {}
    step = SIDE // 10
    for y in range(south, north, step):
        found = crossings(rings, y + step / 2)
        for start, end in zip(found[::2], found[1::2]):
            for x in range(max(west, int(start // step) * step), min(east, int(end) + step), step):
                if start <= x + step / 2 < end:
                    corner = (x // SIDE * SIDE, y // SIDE * SIDE)
                    result[corner] = result.get(corner, 0) + 1
    return result
