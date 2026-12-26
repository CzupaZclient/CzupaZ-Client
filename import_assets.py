"""Copy only known graphical resources from a local CzupaZ Portable folder."""
import hashlib, json, sys, zipfile
from pathlib import Path
root = Path(__file__).resolve().parent
data = Path(sys.argv[1]) / 'Dane'
with zipfile.ZipFile(data/'hud1.21.11.jar') as jar:
    for rel, sha in json.loads((root/'assets.json').read_text()).items():
        target = (root/rel).resolve()
        if not target.is_relative_to(root) or target.suffix not in {'.png','.ttf'}:
            raise ValueError(rel)
        content = jar.read(rel[7:]) if rel.startswith('design/') else (data/target.name).read_bytes()
        if hashlib.sha256(content).hexdigest() != sha:
            raise ValueError('Wrong asset: '+rel)
        target.parent.mkdir(parents=True,exist_ok=True)
        target.write_bytes(content)
print('Verified graphical assets')
