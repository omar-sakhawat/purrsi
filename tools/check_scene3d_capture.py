#!/usr/bin/env python3
"""Reject essentially blank QA frames; passing this is not proof of correct 3D or animation."""
from collections import Counter
import sys
from PIL import Image

path = sys.argv[1]
with Image.open(path) as image:
    image = image.convert("RGB")
    w, h = image.size
    center = image.crop((w // 5, h // 5, w * 4 // 5, h * 4 // 5)).resize((120, 120))
    pixels = list(center.getdata())
    dominant = Counter(pixels).most_common(1)[0][1] / len(pixels)
    colors = len(set(pixels))
    print(f"3D screenshot {w}x{h}: center colors={colors}, dominant pixel fraction={dominant:.3f}")
    if dominant > 0.98 or colors < 12:
        raise SystemExit("3D screenshot is blank or nearly uniform; inspect launch and renderer logs")
