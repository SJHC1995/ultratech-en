"""Render exported shared conduit boxes, not textures or an in-game screenshot."""
from __future__ import annotations

import argparse
from array import array
import json
import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


def render(source: Path, output: Path) -> None:
    rows = json.loads(source.read_text(encoding='ascii'))
    width, height = 1480, 870
    image = Image.new('RGB', (width, height), '#101620')
    draw = ImageDraw.Draw(image)
    font = ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 23)
    small = ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 16)
    materials = {}
    texture_root = Path('src/generated/resources/assets/ultratech/textures/block/conduit')
    for surface in ('jacket','metal','contact','marker'):
        path = texture_root / (surface+'.png')
        if path.exists():
            with Image.open(path) as tile:
                materials[surface] = tile.convert('RGB').copy()
    depth_buffer = array('f', [-float('inf')]) * (width * height)
    pixels = image.load()

    def triangle(vertices, rgb, surface, direction) -> None:
        (ax,ay,az),(bx,by,bz),(cx,cy,cz) = [p[:3] for p in vertices]
        denominator = (by-cy)*(ax-cx)+(cx-bx)*(ay-cy)
        if abs(denominator) < 1e-9:
            return
        for y in range(max(0,math.floor(min(ay,by,cy))), min(height,math.ceil(max(ay,by,cy)))):
            for x in range(max(0,math.floor(min(ax,bx,cx))), min(width,math.ceil(max(ax,bx,cx)))):
                u = ((by-cy)*(x+.5-cx)+(cx-bx)*(y+.5-cy))/denominator
                v = ((cy-ay)*(x+.5-cx)+(ax-cx)*(y+.5-cy))/denominator
                w = 1-u-v
                if min(u,v,w) < -1e-7:
                    continue
                depth = u*az+v*bz+w*cz
                index = y*width+x
                if depth > depth_buffer[index]:
                    depth_buffer[index] = depth
                    color = rgb
                    if surface in materials:
                        px,py,pz = [u*vertices[0][i]+v*vertices[1][i]+w*vertices[2][i] for i in (3,4,5)]
                        tu,tv = (pz,16-py) if direction in (4,5) else (px,pz) if direction in (0,1) else (px,16-py)
                        tile = materials[surface]
                        texel = tile.getpixel((int(tu*2)%32,int(tv*2)%32))
                        color = tuple(int(rgb[i]*texel[i]/255) for i in range(3))
                    pixels[x,y] = color
    draw.text((20, 12), 'UltraTech | sci-fi industrial cable study', font=font, fill='#e1e8f0')
    draw.text((20, 45), 'Production geometry and material tiles | software preview, not an in-game screenshot', font=small, fill='#96a7bd')
    for index, row in enumerate(rows):
        col, line = index % 4, index // 4
        x0, y0 = 12 + col * 367, 83 + line * 387
        draw.rounded_rectangle((x0, y0, x0+356, y0+374), radius=9, fill='#1d2938', outline='#34465b')
        draw.text((x0+12, y0+12), row['name'], font=font, fill='#e1e8f0')
        faces = []
        geometry = row.get('faces', row['parts'])
        for part in geometry:
            a,b,c,d,e,f = part['box']
            # Facing camera: UP=1, NORTH=2, EAST=5 in Direction's stable 1.20.1 order.
            candidates = [
                (1, [(a,e,c),(a,e,f),(d,e,f),(d,e,c)], 1.08),
                (2, [(a,b,c),(a,e,c),(d,e,c),(d,b,c)], .72),
                (5, [(d,b,c),(d,e,c),(d,e,f),(d,b,f)], .90),
            ]
            for face, points, shade in candidates:
                if ('direction' in part and part['direction'] != face) or part.get('open',0) & (1 << face):
                    continue
                rgb = tuple(min(255, int(((part['color'] >> shift) & 255)*shade)) for shift in (16,8,0))
                polygon = [(x0+178+(x+z-16)*9, y0+212+(x-z)*4.5-(y-8)*9, x+y-z,x,y,z) for x,y,z in points]
                faces.append((polygon, rgb, part.get('surface'), face))
        for polygon, rgb, surface, direction in faces:
            triangle([polygon[0],polygon[1],polygon[2]],rgb,surface,direction)
            triangle([polygon[0],polygon[2],polygon[3]],rgb,surface,direction)
    output.parent.mkdir(parents=True, exist_ok=True)
    image.save(output, 'PNG')
    print(output.resolve())


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--input', type=Path, default=Path('run-gametest/conduit-preview/geometry.json'))
    parser.add_argument('--output', type=Path, default=Path('tmp/conduit-visual-batch/geometry-preview.png'))
    args = parser.parse_args()
    render(args.input, args.output)
