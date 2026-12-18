import json
import struct
import tempfile
import unittest
from pathlib import Path

from validate_purrsi_cat import REQUIRED_CLIPS, inspect, read_glb


class ValidateCharacterTest(unittest.TestCase):
    def valid(self):
        return {'nodes': [{'name': 'Head'}, {'name': 'Neck'}], 'skins': [{}],
                'meshes': [{'extras': {'targetNames': ['mouthOpen']}}],
                'animations': [{'name': name} for name in REQUIRED_CLIPS]}

    def test_complete_contract(self):
        self.assertTrue(inspect(self.valid())['passed'])

    def test_incomplete_and_external_resources(self):
        model = self.valid()
        model['animations'] = []
        model['images'] = [{'uri': 'texture.png'}]
        issues = inspect(model)['issues']
        self.assertTrue(any('missing clips' in issue for issue in issues))
        self.assertTrue(any('external resources' in issue for issue in issues))

    def test_glb_header(self):
        payload = json.dumps(self.valid()).encode()
        payload += b' ' * (-len(payload) % 4)
        blob = struct.pack('<4sII', b'glTF', 2, 20 + len(payload)) + struct.pack('<I4s', len(payload), b'JSON') + payload
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / 'cat.glb'
            path.write_bytes(blob)
            self.assertTrue(inspect(read_glb(path))['passed'])
            path.write_bytes(blob[:-1])
            with self.assertRaises(ValueError):
                read_glb(path)


if __name__ == '__main__':
    unittest.main()
