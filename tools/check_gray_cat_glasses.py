#!/usr/bin/env python3
"""Detect a significant eye-region pixel change in the debug accessory probe.

Not a general object detector and not proof of animation or visual quality.
"""
import sys
from PIL import Image, ImageChops

with Image.open(sys.argv[1]) as a, Image.open(sys.argv[2]) as b:
    a, b = a.convert('RGB'), b.convert('RGB')
    if a.size != b.size:
        raise SystemExit('Mismatched screenshot dimensions')
    w, h = a.size
    region = (int(w * .25), int(h * .31), int(w * .75), int(h * .45))
    diff = ImageChops.difference(a.crop(region), b.crop(region))
    changed = sum(1 for p in diff.getdata() if max(p) > 25)
    print('Glasses eye-region changed pixels:', changed)
    if changed < 1500:
        raise SystemExit('Glasses did not visibly change in the expected region')
