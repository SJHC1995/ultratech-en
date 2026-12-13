"""Generate six add-on machine sockets; never rewrite the 64 copper body meshes."""
import importlib.util
import json
import math
from pathlib import Path

import numpy as np

ROOT=Path(__file__).resolve().parents[1]
s=importlib.util.spec_from_file_location('network',ROOT/'scripts/prepare-copper-network-study.py')
g=importlib.util.module_from_spec(s);s.loader.exec_module(g)


def main():
    shapes=g.load_shapes()
    assert (g.MODELS/'materials.mtl').exists()
    report=[]
    for index,axis in enumerate(g.DIRECTIONS):
        mesh=shapes.Mesh(f'copper_endpoint_{index:02d}')
        # A short boot, compression nut and mounting flange; no long square arm.
        mesh.lathe(g.CENTER,axis,[(5.,1.64),(5.12,1.84),(5.65,1.84),(5.9,1.96)],
                   'rubber',inner=1.56)
        mesh.lathe(g.CENTER,axis,[(5.8,1.94),(5.95,2.32),(6.55,2.32),(6.7,2.06)],
                   'steel',sides=6,inner=1.56)
        mesh.lathe(g.CENTER,axis,[(6.6,2.05),(6.8,2.6),(7.75,2.6),(8.,2.4)],
                   'gunmetal',inner=1.56,cap=False)
        # Cap only the rear annulus. At the machine boundary the side walls
        # meet its face; omitting a coplanar front annulus avoids z-fighting.
        u,v=shapes.basis(axis)
        def ring(radius):
            return [g.CENTER+axis*6.6+radius*(math.cos(math.pi/8+j*math.pi/4)*u
                    +math.sin(math.pi/8+j*math.pi/4)*v) for j in range(8)]
        outer,inner=ring(2.05),ring(1.56)
        for j in range(8):
            k=(j+1)%8
            mesh.face([outer[j],outer[k],inner[k],inner[j]],'gunmetal',-axis)
        points=np.concatenate([p for p,_ in mesh.faces])
        assert np.isfinite(points).all() and points.min()>=-1e-7 and points.max()<=16+1e-7
        along=(points-g.CENTER)@axis
        assert abs(along.min()-5.)<1e-7 and abs(along.max()-8.)<1e-7
        # Geometry at the boundary is a ring, never a second visible face
        # occupying the same plane as the machine's own solid face.
        for points,_ in mesh.faces:
            assert not np.all(np.abs((points-g.CENTER)@axis-8.)<1e-7)
        count=g.write_mesh(shapes,mesh)
        report.append({'direction':index,'quads':count,'start_pixels':5.,'end_pixels':8.,
                       'within_block':True,'no_coplanar_machine_face':True})
    (g.AUDIT/'endpoint-mesh-validation.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print('PASS: six bounded annular sockets; body meshes and production resources untouched')


if __name__=='__main__':main()
