
from pathlib import Path
from PIL import Image
import colorsys

folder = (
    Path(__file__).resolve().parent
    / "src/main/resources/resources/views/res"
)

source = folder / "redcoin.png"

if not source.is_file():
    raise FileNotFoundError(source)

original = Image.open(source).convert("RGBA")


def recolour(filename, hue):

    image = original.copy()
    pixels = []

    for r, g, b, a in original.getdata():

        h, s, v = colorsys.rgb_to_hsv(
            r / 255, g / 255, b / 255
        )

        if a > 0 and s > 0.10:

            r, g, b = colorsys.hsv_to_rgb(
                hue / 360, s, v
            )

            pixels.append((
                round(r * 255),
                round(g * 255),
                round(b * 255),
                a
            ))

        else:
            pixels.append((r, g, b, a))

    image.putdata(pixels)

    destination = folder / filename

    image.save(destination)

    print("Created:", destination)


recolour("shieldcoin.png", 130)
recolour("slowmotioncoin.png", 275)
