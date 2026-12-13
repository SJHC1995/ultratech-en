"""Audit generated creative-power art without modifying runtime logic or resources."""
import json
from pathlib import Path
from PIL import Image
import numpy as np

ROOT=Path(__file__).resolve().parents[1]
GENERATED=ROOT/'src/generated/resources/assets/ultratech'
MAIN=ROOT/'src/main/resources/assets/ultratech'


def read(path):
    assert not (MAIN/path).exists(), 'Unexpected higher-priority override: '+path
    return json.loads((GENERATED/path).read_text(encoding='utf-8'))


def closest_distance(tri):
    a,b,c=tri;ab=b-a;ac=c-a
    n=np.cross(ab,ac);n=n/np.linalg.norm(n)
    # The projection of the origin onto the triangle's plane.
    projected=n*np.dot(n,a)
    v=projected-a
    d00=np.dot(ab,ab);d01=np.dot(ab,ac);d11=np.dot(ac,ac)
    d20=np.dot(v,ab);d21=np.dot(v,ac);den=d00*d11-d01*d01
    u=(d11*d20-d01*d21)/den;w=(d00*d21-d01*d20)/den
    if u>=0 and w>=0 and u+w<=1:return np.linalg.norm(projected)
    distances=[]
    for p,q in [(a,b),(b,c),(c,a)]:
        d=q-p;t=np.clip(-np.dot(p,d)/np.dot(d,d),0,1)
        distances.append(np.linalg.norm(p+d*t))
    return min(distances)


def audit_obj(path,inventory=False):
    assert not (MAIN/path).exists(),path
    vertices=[];normals=[];uv=[];triangles=[];groups={};group='';material=''
    for line in (GENERATED/path).read_text(encoding='ascii').splitlines():
        fields=line.split()
        if not fields or line.startswith('#'):continue
        kind=fields[0]
        if kind=='v':vertices.append([float(v) for v in fields[1:]])
        elif kind=='vn':normals.append([float(v) for v in fields[1:]])
        elif kind=='vt':uv.append([float(v) for v in fields[1:]])
        elif kind=='g':group=fields[1]
        elif kind=='usemtl':material=fields[1]
        elif kind=='mtllib':assert fields[1]=='creative_power_shell.mtl'
        elif kind=='f':
            assert len(fields)==4
            indices=[list(map(int,x.split('/'))) for x in fields[1:]]
            points=np.array([vertices[x[0]-1] for x in indices])
            actual=np.cross(points[1]-points[0],points[2]-points[0]);size=np.linalg.norm(actual)
            assert size>1e-10,(path,group)
            actual=actual/size
            for index in indices:
                n=np.array(normals[index[2]-1]);assert abs(np.linalg.norm(n)-1)<1e-6
                assert np.dot(actual,n)>.99999,(path,group)
                assert all(-1e-8<=v<=1+1e-8 for v in uv[index[1]-1])
            assert material in {'graphite','steel','titanium','ceramic','amber','signal','contact','core'}
            triangles.append(points)
            groups.setdefault(group,[]).append((points,material))
    verts=np.array(vertices)
    assert np.isfinite(verts).all() and (verts>=0).all() and (verts<=1).all()
    ports={name:faces for name,faces in groups.items() if name.startswith('port_')}
    assert len(ports)==6
    assert len([name for name in groups if name.startswith('yoke_')])==12
    for name,(axis,high) in {'down':(1,False),'up':(1,True),'north':(2,False),'south':(2,True),'west':(0,False),'east':(0,True)}.items():
        contacts=np.concatenate([p for p,m in ports['port_'+name] if m=='contact'])
        assert np.allclose(contacts[:,axis],1 if high else 0)
        for a in range(3):
            if a!=axis:
                assert abs(contacts[:,a].min()-5.5/16)<1e-8
                assert abs(contacts[:,a].max()-10.5/16)<1e-8
    if inventory:
        assert 'inventory_core' in groups and 'inventory_cage' in groups
    else:
        assert all(not name.startswith('inventory_') for name in groups)
        assert not np.any(np.all(np.abs(verts-.5)>.35,axis=1)), 'Old corner posts returned'
        clearance=min(closest_distance(p-.5) for p in triangles)
        assert clearance>.375,clearance
    return {'triangles':len(triangles),'groups':len(groups),'minimum_core_clearance':None if inventory else float(clearance)}


def main():
    state=read('blockstates/creative_energy_core.json')
    assert state['variants']['']['model']=='ultratech:block/creative_energy_core'
    item=read('models/item/creative_energy_core.json')
    assert item['parent']=='ultratech:block/creative_energy_core_inventory'
    model=read('models/block/creative_energy_core.json')
    assert model['parent']=='minecraft:block/block'
    assert model['loader']=='forge:obj' and model['model']=='ultratech:models/block/creative_power_shell.obj'
    assert model['automatic_culling'] is False and model['emissive_ambient'] is False
    assert model['shade_quads'] is True and model['flip_v'] is False
    inventory=read('models/block/creative_energy_core_inventory.json')
    assert inventory['loader']=='forge:obj' and inventory['model']=='ultratech:models/block/creative_power_shell_inventory.obj'
    world=audit_obj('models/block/creative_power_shell.obj')
    item_mesh=audit_obj('models/block/creative_power_shell_inventory.obj',True)
    surfaces=('panel','rail','shoulder','socket','bolt','core','shell')
    assert set(model['textures'])==set(surfaces)|{'particle'}
    for name in surfaces:
        assert model['textures'][name]=='ultratech:block/creative_power/'+name
        file='textures/block/creative_power/'+name+'.png'
        assert not (MAIN/file).exists(),file
        with Image.open(GENERATED/file) as image:
            assert image.size==(32,32)
            assert image.convert('RGBA').getchannel('A').getextrema()==(255,255)
    mtl=GENERATED/'models/block/creative_power_shell.mtl'
    assert not (MAIN/'models/block/creative_power_shell.mtl').exists()
    assert mtl.read_text(encoding='ascii').count('newmtl ')==8
    for line in mtl.read_text(encoding='ascii').splitlines():
        if line.startswith('map_Kd '):
            assert (GENERATED/('textures/'+line.split(':',1)[1]+'.png')).is_file(),line
    report={'world_mesh':world,'inventory_mesh':item_mesh,'opaque_32px_textures':7,'centered_flush_supply_faces':6,
            'inventory_static_core':True,'higher_priority_overrides':False}
    out=ROOT/'tmp/creative-power-shell-r2';out.mkdir(parents=True,exist_ok=True)
    (out/'static-audit.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print('PASS faceted shell: six seats, twelve yokes, winding, normals, bounds, core clearance and seven 32px textures')


if __name__=='__main__':main()
