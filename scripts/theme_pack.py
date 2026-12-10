"""Validate the declarative test channel, optionally freeze its content for Play."""
import hashlib
import json
import re
import shutil
import sys
from pathlib import Path

root = Path(__file__).resolve().parents[1] / 'patches/v1'
pack = json.loads((root / 'manifest.json').read_text())
assert pack['schema'] == 1 and type(pack['revision']) is int and 0 < pack['revision'] < 2**31
def label(value):
    return isinstance(value, str) and 0 < len(value.strip()) <= 100

assert label(pack['heading']) and len(pack['collections']) == 4
assert sorted(row['position'] for row in pack['collections']) == [0, 1, 2, 3]
for row, valid in zip(pack['collections'], [range(9), range(9,11), range(11,13), range(13,15)]):
    assert row['cover'] in valid and all(label(row[k]) for k in ('title','subtitle'))
    assert all(re.fullmatch(r'#[0-9a-fA-F]{6}',row[k]) for k in ('color','ink'))
assert len(pack['images']) <= 30
assert sum(image['bytes'] for image in pack['images'].values()) <= 24 * 1024 * 1024
output = Path(sys.argv[1]) if len(sys.argv) > 1 else None
if output:
    output.mkdir(parents=True, exist_ok=True)
    # Remove artwork withdrawn from this full snapshot.
    for old in output.glob('*.webp'):
        old.unlink()
home = pack.get('homeArt', {})
if home:
    assert set(home) == {f'home{k}' for k in range(6)}
all_images = {**pack['images'], **home}
assert sum(image['bytes'] for image in all_images.values()) <= 24 * 1024 * 1024
for key, image in all_images.items():
    assert re.fullmatch(r'home[0-5]|pets[0-5]|scenes[0-8]|portrait([6-9]|1[0-4])',key)
    assert re.fullmatch(r'[0-9a-f]{64}',image['sha256'])
    path = root / 'art' / (image['sha256'] + '.webp')
    data = path.read_bytes()
    assert len(data) == image['bytes'] <= 3 * 1024 * 1024
    assert data[:4] == b'RIFF' and data[8:12] == b'WEBP'
    assert hashlib.sha256(data).hexdigest() == image['sha256']
    if output:
        shutil.copyfile(path, output / (key + '.webp'))
if output:
    pack['bundled'] = True
    (output / 'manifest.json').write_text(json.dumps(pack, ensure_ascii=False))
print('Validated content revision',pack['revision'])
