"""Generate test-only image buffers in a clean checkout. Never upload this build."""
from pathlib import Path
import json
from PIL import Image

for key in json.loads(Path("assets.json").read_text()):
    path = Path(key)
    if path.suffix != ".png":
        continue
    if path.exists():
        raise FileExistsError(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    size = {"winter":(1672,941),"mono":(1254,1254),"sky":(2048,1152),"frost":(2048,2048),
            "atlas":(1942,809),"orbit":(2172,724),"clover":(15,15),"cloth":(16,16)}.get(path.stem,(512,512))
    Image.new("RGBA",size,(22,27,42,255)).save(path)
