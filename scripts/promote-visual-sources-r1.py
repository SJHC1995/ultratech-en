"""One-time import of original reviewed art; normal builds never depend on tmp/.

Machine geometry/PNGs become authored assets. Copper procedural body variants
and the reviewed R3 terminal become shared geometry data for mesh AND collision.
Existing destination files are refused, not silently replaced.
"""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import shutil
import sys
import types
import numpy as np
from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'src/main/resources/assets/ultratech'
STUDY=ROOT/'tmp/conduit-client-audit/game/resourcepacks'


def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    out=importlib.util.module_from_spec(spec);sys.modules[name]=out;spec.loader.exec_module(out)
    return out


def bounds(points):
    p=np.asarray(points).reshape(-1,3)
    return [*map(float,p.min(axis=0)),*map(float,p.max(axis=0))]


def obj_faces(path):
    vertices=[];material='';faces=[]
    for line in path.read_text(encoding='ascii').splitlines():
        s=line.split()
        if not s:continue
        if s[0]=='v':vertices.append([float(x)*16 for x in s[1:]])
        elif s[0]=='usemtl':material=s[1]
        elif s[0]=='f':faces.append((np.array([vertices[int(x.split('/')[0])-1] for x in s[1:]]),material))
    return faces


def flatten(faces):
    out=[]
    for points,mat in faces:
        polygons=[points] if len(points)<=4 else [points[[0,i,i+1]] for i in range(1,len(points)-1)]
        for p in polygons:
            out.append({'points':[[round(float(x),9) for x in v] for v in p],'material':mat})
    return out


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--import-from-study',action='store_true',required=True)
    parser.parse_args()
    shape=module('promoted_shape_source',ROOT/'scripts/design-copper-cable-study.py')
    network=module('promoted_network_source',ROOT/'scripts/prepare-copper-network-study.py')
    base=shape.Mesh

    class TraceMesh(base):
        def __init__(self,name):super().__init__(name);self.bounds=[]
        def lathe(self,*args,**kwargs):
            before=len(self.faces);super().lathe(*args,**kwargs)
            self.bounds.append(bounds(np.concatenate([p for p,_ in self.faces[before:]])))

    shape.Mesh=TraceMesh
    sweep=network.sweep;junction=network.junction

    def trace_sweep(mod,mesh,*args,**kwargs):
        rings=sweep(mod,mesh,*args,**kwargs)
        for a,b in zip(rings,rings[1:]):mesh.bounds.append(bounds([a,b]))
        return rings

    def trace_junction(mod,mesh,directions):
        planar=any(all(abs(np.dot(axis,d))<.1 for d in directions) for axis in network.DIRECTIONS[[1,3,5]])
        if not planar:mesh.bounds.append([5.35]*3+[10.65]*3)
        junction(mod,mesh,directions)

    network.sweep=trace_sweep;network.junction=trace_junction
    copper=STUDY/'copper-shape-study-v2/assets/ultratech_cable_study/models/block'
    palette={};current=''
    for line in (copper/'materials.mtl').read_text().splitlines():
        s=line.split()
        if s and s[0]=='newmtl':current=s[1]
        elif s and s[0]=='Kd':
            rgb=[round(float(x)*255) for x in s[1:]];palette[current]=(rgb[0]<<16)|(rgb[1]<<8)|rgb[2]
    variants={}
    for mask in range(64):
        mesh=network.mesh_for(shape,mask);generated=flatten(mesh.faces)
        reviewed=flatten(obj_faces(copper/f'copper_network_{mask:02d}.obj'))
        assert len(generated)==len(reviewed),(mask,len(generated),len(reviewed))
        for a,b in zip(generated,reviewed):
            assert a['material']==b['material'] and np.allclose(a['points'],b['points'],atol=1e-7,rtol=0),mask
        variants[str(mask)]={'faces':generated,'bounds':[[round(v,9) for v in b] for b in mesh.bounds]}
    terminal=STUDY/'electrolyzer-whole-r1/assets/ultratech_cable_study/models/block/copper_endpoint_03.obj'
    terminal_faces=obj_faces(terminal)
    data={'format_version':1,'credit':'Original UltraTech copper network and reviewed R3 terminal geometry.',
          'materials':palette,'variants':variants,
          'terminal_south':{'faces':flatten(terminal_faces),'bounds':[bounds(np.concatenate([p for p,_ in terminal_faces]))]}}
    model_source=STUDY/'electrolyzer-whole-r1/assets/ultratech_whole_study/models/block/water_electrolyzer.json'
    machine=json.loads(model_source.read_text(encoding='utf-8'))
    assert len(machine['elements'])==38
    destinations={}
    texroot=ASSETS/'textures/block/machines/water_electrolyzer'
    for key,value in machine['textures'].items():
        namespace,path=value.split(':',1)
        source=STUDY/'electrolyzer-whole-r1/assets'/namespace/'textures'/(path+'.png')
        with Image.open(source) as image:
            assert image.size==(32,32) and image.convert('RGBA').getchannel('A').getextrema()==(255,255)
        name=Path(path).name.removeprefix('ut_whole_')
        destinations[texroot/(name+'.png')]=source.read_bytes()
        machine['textures'][key]='ultratech:block/machines/water_electrolyzer/'+name
    machine['credit']='Original UltraTech neutral electrolysis machine, promoted from the reviewed Blockbench source.'
    destinations[ASSETS/'models/block/machines/water_electrolyzer.json']=(json.dumps(machine,indent=2)+'\n').encode('ascii')
    destinations[ASSETS/'geometry/copper_cable.json']=(json.dumps(data,separators=(',',':'))+'\n').encode('ascii')
    for path in destinations:assert not path.exists(),path
    for path,content in destinations.items():path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(content)
    report={'machine_elements':38,'machine_textures':11,'copper_masks':64,'terminal_faces':len(terminal_faces),
            'files':[{'path':str(p.relative_to(ROOT)).replace('\\','/'),'sha256':hashlib.sha256(b).hexdigest()} for p,b in destinations.items()]}
    out=ROOT/'tmp/production-visual-r1';out.mkdir(parents=True,exist_ok=True)
    (out/'source-import.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print('Imported authored machine art and 64 copper variants with traced solid bounds; existing sources refused')


if __name__=='__main__':main()
