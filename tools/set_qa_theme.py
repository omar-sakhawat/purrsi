#!/usr/bin/env python3
"""Set a theme in an emulator-only SharedPreferences XML (never on user data)."""
import sys
import xml.etree.ElementTree as ET

path, theme = sys.argv[1:]
if theme not in {'ocean', 'cyber', 'sakura', 'arcade', 'glass', 'synthwave', 'noir', 'nothing', 'brutal', 'holo', 'matrix', 'ember', 'gold'}:
    raise SystemExit('unsupported reference-backed theme')
tree = ET.parse(path)
root = tree.getroot()
for item in root.findall('string'):
    if item.get('name') == 'purr_v137_app_skin':
        item.text = theme
        break
else:
    ET.SubElement(root, 'string', {'name': 'purr_v137_app_skin'}).text = theme
tree.write(path, encoding='utf-8', xml_declaration=True)
