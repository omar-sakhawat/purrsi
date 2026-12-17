#!/usr/bin/env python3
"""Return tap coordinates only for the unrelated Pixel Launcher's ANR dialog."""
import re
import sys
import xml.etree.ElementTree as ET

root = ET.parse(sys.argv[1]).getroot()
texts = [node.get('text', '') for node in root.iter('node')]
if not any('Pixel Launcher' in text and "isn't responding" in text for text in texts):
    raise SystemExit('Not a verified Pixel Launcher ANR; refusing to dismiss')
buttons = [node for node in root.iter('node') if node.get('text') == 'Close app']
if len(buttons) != 1:
    raise SystemExit('Expected exactly one Close app button')
match = re.fullmatch(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', buttons[0].get('bounds', ''))
if not match:
    raise SystemExit('Missing button bounds')
x1, y1, x2, y2 = map(int, match.groups())
print((x1+x2)//2, (y1+y2)//2)
