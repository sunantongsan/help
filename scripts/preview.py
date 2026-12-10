"""Package the same Android UI as a standalone, offline preview."""
import base64
import json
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
html = html.replace('<link rel="stylesheet" href="style.css">', "<style>" + (assets / "style.css").read_text() + "</style>")
html = html.replace('<script defer src="app.js"></script>', "")
html = html.replace("</body>", "<script>const ART=" + json.dumps(art) + ";\n" + script + "</script></body>")
(output / "Baan-Muea-Wan-Wan.html").write_text(html)
