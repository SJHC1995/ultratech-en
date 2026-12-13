"""Regression tests for the isolated sprite import's binary alpha contract."""
import importlib.util
from pathlib import Path
import unittest

from PIL import Image

SPEC = importlib.util.spec_from_file_location(
    "copper_icon_preview", Path(__file__).resolve().parents[1] /
    "prepare-copper-icon-preview.py")
MODULE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(MODULE)


class CopperIconAlphaTests(unittest.TestCase):
    def test_binary_alpha_and_no_rgb_changes(self):
        source = Image.new("RGBA", (8, 1))
        values = [0, 1, 16, 127, 128, 212, 254, 255]
        source.putdata([(41, 78, 96, value) for value in values])
        result = MODULE.cutout_alpha(source)
        self.assertEqual(list(result.getchannel("A").getdata()),
                         [0, 0, 0, 0, 255, 255, 255, 255])
        self.assertEqual(source.convert("RGB").tobytes(),
                         result.convert("RGB").tobytes())
        self.assertEqual(source.getpixel((1, 0))[3], 1)

    def test_idempotent(self):
        source = Image.new("RGBA", (32, 32), (5, 9, 12, 254))
        first = MODULE.cutout_alpha(source)
        self.assertEqual(first.tobytes(), MODULE.cutout_alpha(first).tobytes())

    def test_reject_invalid_threshold(self):
        for threshold in [0, 256]:
            with self.assertRaises(ValueError):
                MODULE.cutout_alpha(Image.new("RGBA", (1, 1)), threshold)

    def test_sides_only_on_exposed_boundary_and_opaque_uvs(self):
        image = Image.new("RGBA", (32, 32))
        for point in [(10, 10), (11, 10), (11, 11)]:
            image.putpixel(point, (41, 78, 96, 255))
        model = MODULE.extruded_model(image)
        self.assertNotIn("parent", model)
        sides = model["elements"]
        self.assertEqual(len(sides), 3)
        self.assertEqual(sum(len(e["faces"]) - 2 for e in sides), 8)
        for element in sides:
            for face in element["faces"].values():
                u0, v0, u1, v1 = face["uv"]
                for u, v in [(u0, v0), (u1, v1)]:
                    self.assertEqual(image.getpixel((int(u * 2), int(v * 2)))[3], 255)

    def test_reject_nonbinary_model_input(self):
        with self.assertRaises(ValueError):
            MODULE.extruded_model(Image.new("RGBA", (32, 32), (1, 2, 3, 253)))


if __name__ == "__main__":
    unittest.main()
