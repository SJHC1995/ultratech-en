"""Simplified cast port boss, authored and inspected through Blockbench MCP.

Five port cubes plus one opaque housing-context cube. No production changes.
The cable boot is a separate experimental variant; existing OBJ files are read
but never overwritten. This is not a complete electrolyzer model.
"""
import argparse
import base64
import hashlib
import importlib.util
import json
from pathlib import Path
import math
import shutil

import numpy as np

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'tmp/conduit-client-audit/cast-port-boss-r3'
spec=importlib.util.spec_from_file_location('port',ROOT/'scripts/build-recessed-port-blockbench-study.py')
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base);base.OUT=OUT
spec=importlib.util.spec_from_file_location('network',ROOT/'scripts/prepare-copper-network-study.py')
network=importlib.util.module_from_spec(spec);spec.loader.exec_module(network)
SIDES=base.SIDES


def parts():
    b=base.element
    return [
        # A continuous opaque wall closes every viewing ray behind the socket.
        b('opaque_housing_context',[0,0,1],[16,16,3],'housing'),
        b('cast_boss_left',[4.5,4.5,0],[5.75,11.5,1],'boss',('north','west','east','up','down')),
        b('cast_boss_right',[10.25,4.5,0],[11.5,11.5,1],'boss',('north','west','east','up','down')),
        b('cast_boss_upper',[5.75,10.25,0],[10.25,11.5,1],'boss',('north','up','down')),
        b('cast_boss_lower',[5.75,4.5,0],[10.25,5.75,1],'boss',('north','up','down')),
        # 1/8-unit separation from the housing wall prevents coplanar drawing.
        b('dark_bore_floor',[5.75,5.75,.875],[10.25,10.25,1],'bore',('north',)),
    ]


def make_variant():
    shapes=network.load_shapes();axis=np.array((0.,0.,1.));center=network.CENTER
    mesh=shapes.Mesh('copper_endpoint_boot_r3_03')
    mesh.lathe(center,axis,[(4.3,1.64),(4.45,1.72),(5.65,1.9),(5.85,1.96)],'rubber',inner=1.56)
    # Nut and terminal flange retain the original prototype profiles.
    mesh.lathe(center,axis,[(5.8,1.94),(5.95,2.32),(6.55,2.32),(6.7,2.06)],'steel',sides=6,inner=1.56)
    mesh.lathe(center,axis,[(6.6,2.05),(6.8,2.6),(7.75,2.6),(8.,2.4)],'gunmetal',inner=1.56,cap=False)
    u,v=shapes.basis(axis)
    def ring(radius):
        return [center+axis*6.6+radius*(math.cos(math.pi/8+j*math.pi/4)*u+math.sin(math.pi/8+j*math.pi/4)*v) for j in range(8)]
    outer,inner=ring(2.05),ring(1.56)
    for j in range(8):
        k=(j+1)%8;mesh.face([outer[j],outer[k],inner[k],inner[j]],'gunmetal',-axis)
    points=np.concatenate([p for p,_ in mesh.faces])
    assert points.min()>=-1e-7 and points.max()<=16+1e-7
    assert abs(((points-center)@axis).min()-4.3)<1e-7
    assert abs(((points-center)@axis).max()-8.)<1e-7
    assert not any(np.all(np.abs((p-center)@axis-8.)<1e-7) for p,_ in mesh.faces)
    directory=OUT/'obj';directory.mkdir(exist_ok=True)
    previous=network.MODELS;network.MODELS=directory
    try:quads=network.write_mesh(shapes,mesh)
    finally:network.MODELS=previous
    return directory/(mesh.name+'.obj'),quads


def create(client,name,format_id):
    r=client.tool('create_project',{'name':name,'format':format_id})
    uri=next(b['uri'] for b in r['content'] if b.get('type')=='resource_link')
    client.tool('trigger_action',{'action':'project_window','confirmDialog':False})
    values={'texture_size':[32,32],'uv_mode':'face_uv'}
    if format_id=='java_block':values['java_block_version']='1.9.0'
    client.tool('fill_dialog',{'values':json.dumps(values),'confirm':True})
    return uri


def materials(client,source=None):
    if source:
        for t in source['textures']:
            client.tool('create_texture',{'name':t['name'],'width':32,'height':32,'data':t['source']})
        return
    client.tool('set_mode',{'mode_id':'paint'})
    for name,color in (('housing','#586e79'),('boss','#586e79'),('bore','#233540')):
        client.tool('create_texture',{'name':'ut_r3_'+name,'width':32,'height':32,'fill_color':color})
    for coords in ([(9,9),(22,9)],[(9,10),(9,22)]):
        client.tool('paint_with_brush',{'texture_id':'ut_r3_boss',
            'coordinates':[{'x':x,'y':y} for x,y in coords],
            'brush_settings':{'size':1,'opacity':255,'softness':0,'shape':'square','color':'#7d929d',
                              'blend_mode':'default','aspect_ratio':0},'connect_strokes':True})
    client.tool('set_mode',{'mode_id':'edit'})


def build(client):
    client.tool('add_group',{'name':'five_part_cast_boss_and_housing_context'})
    for p in parts():
        client.tool('place_cube',{'elements':[{k:p[k] for k in ('name','from','to')}],
                                  'group':'five_part_cast_boss_and_housing_context','faces':False})
        client.tool('set_cube_uv',{'id':p['name'],'box_uv':False,'faces':{
            side:{'texture':'ut_r3_'+p['material'],'uv':base.uv(p['from'],p['to'],side)}
            if side in p['faces'] else {'texture':None} for side in SIDES}})


def save(client,uri,stem):
    data=client.call('resources/read',{'uri':uri})['contents'][0]['text']
    (OUT/(stem+'.bbmodel')).write_text(data,encoding='utf-8');return json.loads(data)


def picture(client,stem,position,target,zoom=.7):
    r=client.tool('set_camera_angle',{'view':'ut_cast_boss_r3','position':position,'target':target,
                 'projection':'orthographic','zoom':zoom,'format':'png'})
    for b in r.get('content',[]):
        if b['type']=='image':(OUT/(stem+'.png')).write_bytes(base64.b64decode(b['data']));return
    raise RuntimeError('No viewport frame')


def attach(client,variant):
    directory=network.MODELS
    colors={};current=None
    for line in (directory/'materials.mtl').read_text(encoding='ascii').splitlines():
        f=line.split()
        if f[:1]==['newmtl']:current=f[1]
        if f[:1]==['Kd']:colors[current]=[round(float(x)*255) for x in f[1:]]+[255]
    client.tool('add_group',{'name':'real_copper_body_and_experimental_taper'})
    hashes={}
    for path in (directory/'copper_network_08.obj',variant):
        hashes[str(path.relative_to(ROOT))]=hashlib.sha256(path.read_bytes()).hexdigest()
        verts=[];groups={};current=None
        for line in path.read_text(encoding='ascii').splitlines():
            f=line.split()
            if not f:continue
            if f[0]=='v':
                p=[float(v)*16 for v in f[1:4]];p[2]-=16;verts.append(p)
            elif f[0]=='usemtl':current=f[1]
            elif f[0]=='f':groups.setdefault(current,[]).append([int(v.split('/')[0])-1 for v in f[1:]])
        for material,faces in groups.items():
            ids=sorted({i for face in faces for i in face});mapping={i:j for j,i in enumerate(ids)}
            tex='r3_cable_'+path.stem+'_'+material
            client.tool('create_texture',{'name':tex,'width':32,'height':32,'fill_color':colors[material]})
            client.tool('place_mesh',{'elements':[{'name':path.stem+'_'+material,'vertices':[verts[i] for i in ids],
                          'faces':[[mapping[i] for i in face] for face in faces]}],
                          'texture':tex,'group':'real_copper_body_and_experimental_taper'})
    return hashes


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('phase',choices=['bare','connected']);args=parser.parse_args()
    OUT.mkdir(parents=True,exist_ok=True);client=base.MCP()
    uri=create(client,'UltraTech_cast_boss_R3_'+args.phase,'java_block' if args.phase=='bare' else 'free')
    if args.phase=='bare':materials(client)
    else:materials(client,json.loads((OUT/'bare.bbmodel').read_text(encoding='utf-8')))
    build(client)
    if args.phase=='connected':
        variant,quads=make_variant();hashes=attach(client,variant)
        (OUT/'fixture-sources.json').write_text(json.dumps({'hashes':hashes,'variant_faces':quads},indent=2)+'\n',encoding='ascii')
    project=save(client,uri,args.phase)
    if args.phase=='bare':
        assert project['java_block_version']=='1.9.0'
        r=client.tool('export_model',{'codec_id':'java_block','result_format':'embedded'})
        for b in r['content']:
            if b['type']=='resource' and 'text' in b['resource']:(OUT/'bare.java.json').write_text(b['resource']['text'],encoding='utf-8')
        client.tool('create_offscreen_view',{'id':'ut_cast_boss_r3','width':1100,'height':900,'antialias':False,'copy_view':'none'})
    target=[8,8,-4.5]
    picture(client,args.phase+'-oblique',[32,24,-38],target)
    picture(client,args.phase+'-side',[46,16,-15],target)
    picture(client,args.phase+'-front',[8,8,-50],[8,8,0])
    (OUT/(args.phase+'-identity.json')).write_text(json.dumps({'uri':uri,'parts':parts()},indent=2)+'\n',encoding='ascii')
    print(json.dumps({'phase':args.phase,'boss_cubes':5,'housing_context_cubes':1,
          'port_faces':sum(len(p['faces']) for p in parts() if p['name']!='opaque_housing_context'),
          'total_cube_faces':sum(len(p['faces']) for p in parts()),'native_elements':len(project['elements']),
          'boss_outer':7,'square_bore':4.5,'mating_plane':0,
          'scope':'Editor specimen only. No runtime model or capability changes.'},indent=2))


if __name__=='__main__':main()
