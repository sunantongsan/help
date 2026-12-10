"""Package the same Android UI as a standalone, offline preview."""
import base64
import json
import gzip
from pathlib import Path

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
output = Path("build/preview")
output.mkdir(parents=True, exist_ok=True)
art = {
    path.stem: "data:image/webp;base64," + base64.b64encode(path.read_bytes()).decode()
    for path in sorted((assets / "art").glob("*.webp"))
}
script = (assets / "app.js").read_text().replace("return 'art/'+key+i+'.webp'", "return ART[key+i]")
html = (assets / "index.html").read_text()
css = (assets / "style.css").read_text()
for font in (assets / "fonts").glob("*.ttf"):
    data = base64.b64encode(font.read_bytes()).decode()
    css = css.replace("fonts/" + font.name, "data:font/ttf;base64," + data)
license_text = (assets / "fonts/LICENSE.txt").read_text()
html = html.replace('<link rel="stylesheet" href="style.css">', "<style>" + css + "</style><!--" + license_text + "-->")
meshes = {p.name.split('.')[0]: base64.b64encode(gzip.decompress(p.read_bytes())).decode() for p in (assets / 'world').glob('*.bin.gz')}
shaders = {ext: (assets / 'world' / ('scene.' + ext)).read_text() for ext in ('vert','frag')}
world = (assets / 'world.js').read_text()
html = html.replace('<script defer src="world.js"></script>', '')
html = html.replace('<script defer src="app.js"></script>', "")
script = "const VILLAGE_MESH="+json.dumps(meshes)+"; const VILLAGE_SHADERS="+json.dumps(shaders)+";\n"+world+"\n"+script
html = html.replace("</body>", "<script>const ART=" + json.dumps(art) + ";\n" + script + "</script></body>")
(output / "Baan-Muea-Wan-Wan.html").write_text(html)
