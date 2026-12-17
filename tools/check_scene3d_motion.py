#!/usr/bin/env python3
"""Basic visual motion check for a QA clip; passing is not a quality judgment."""
import sys
from PIL import Image, ImageChops

with Image.open(sys.argv[1]) as first, Image.open(sys.argv[2]) as second:
    first, second = first.convert('RGB'), second.convert('RGB')
    if first.size != second.size:
        raise SystemExit('Animation frames have different dimensions')
    w, h = first.size
    crop = (w // 5, h // 5, w * 4 // 5, h * 4 // 5)
    difference = ImageChops.difference(first.crop(crop), second.crop(crop)).convert('RGB')
    changed = sum(1 for pixel in difference.getdata() if max(pixel) > 15)
    print(f'Animation frame comparison: {changed} changed pixels in center')
    if changed < 100:
        raise SystemExit('No meaningful visible animation detected in the center')
