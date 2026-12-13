"""Build an original complete Water Electrolyzer editor study through MCP.

Uses the accepted-direction cast boss as a component, not a decorated plate.
No production model, registry, recipe, capability or collision is modified.
"""
import argparse
import base64
import hashlib
import importlib.util
import itertools
import json
from pathlib import Path
import shutil

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'tmp/conduit-client-audit/electrolyzer-whole-bb-r1'
spec=importlib.util.spec_from_file_location('cast_boss',ROOT/'scripts/build-cast-port-boss-blockbench-study.py')
boss=importlib.util.module_from_spec(spec);spec.loader.exec_module(boss)
base=boss.base;base.OUT=OUT
SIDES=base.SIDES
MAP={
 'north':dict(zip(SIDES,SIDES)),
 'south':{'north':'south','south':'north','west':'east','east':'west','up':'up','down':'down'},
 'east':{'north':'east','south':'west','west':'north','east':'south','up':'up','down':'down'},
 'west':{'north':'west','south':'east','west':'south','east':'north','up':'up','down':'down'},
}


def transform(p,direction):
    x,y,z=p
    return {'north':[x,y,z],'south':[16-x,y,16-z],
            'east':[16-z,y,x],'west':[z,y,16-x]}[direction]


def part(name,a,b,material,group,omit=(),overrides=None):
    p=base.element(name,a,b,material,tuple(s for s in SIDES if s not in omit),overrides)
    p['group']=group
    p['face_data']={s:{'texture':p['overrides'].get(s,material),'uv':base.uv(a,b,s)} for s in p['faces']}
    return p


def structure():
    body='01_plinth_and_utilities';stack='02_compressed_cell_stack';water='03_internal_water_loop';power='04_dc_collectors'
    result=[
        part('continuous_plinth',[0,0,0],[16,2,16],'plinth',body),
        part('sealed_utilities_housing',[1,2,1],[15,11.5,15],'housing',body,omit=('down',),overrides={'north':'front'}),
        part('rear_control_riser',[1,11.5,14.5],[15,14,15],'housing',body,omit=('down','north')),
        part('front_compression_plate',[3,11.5,1.5],[13,16,3.5],'pressure_plate',stack,omit=('down',)),
        part('rear_compression_plate',[3,11.5,12.5],[13,16,14.5],'pressure_plate',stack,omit=('down',)),
        # Continuous gasket package keeps the cell bank sealed between grooves.
        part('continuous_gasket_package',[4.5,12.25,3.5],[11.5,15.25,12.5],'gasket',stack,omit=('north','south')),
        part('left_tie_rod',[3.25,12.25,2.75],[4.25,13.25,13.25],'tie_rod',stack,omit=('north','south')),
        part('right_tie_rod',[11.75,12.25,2.75],[12.75,13.25,13.25],'tie_rod',stack,omit=('north','south')),
        part('left_water_header',[2,14.5,2.75],[3,15.5,13.25],'water_loop',water,omit=('north','south')),
        part('right_water_header',[13,14.5,2.75],[14,15.5,13.25],'water_loop',water,omit=('north','south')),
        part('left_water_drop',[2,11.5,7.5],[3,14.5,8.5],'water_loop',water,omit=('up','down')),
        part('right_water_drop',[13,11.5,7.5],[14,14.5,8.5],'water_loop',water,omit=('up','down')),
        part('front_dc_collector',[5,11.5,1],[6,14,1.75],'copper',power,omit=('down','south')),
        part('rear_dc_collector',[10,11.5,14.25],[11,14.125,15.125],'copper',power,omit=('down','north')),
    ]
    for i,(a,b) in enumerate(((3.5,5.5),(5.75,7.75),(8,10),(10.25,12.5))):
        result.append(part('cell_cassette_'+str(i+1),[4,12,a],[12,15.5,b],'cell_metal',stack,
                           omit=('north',) if i==0 else ('south',) if i==3 else ()))
    for direction in MAP:
        for original in boss.parts():
            if original['name']=='opaque_housing_context':continue
            corners=[transform(p,direction) for p in itertools.product(*zip(original['from'],original['to']))]
            a=[min(p[i] for p in corners) for i in range(3)];b=[max(p[i] for p in corners) for i in range(3)]
            p=part(direction+'_'+original['name'],a,b,'housing','05_cast_side_bosses')
            p['faces']=[MAP[direction][s] for s in original['faces']]
            p['face_data']={MAP[direction][s]:{'texture':'bore' if original['material']=='bore' else 'boss',
                                            'uv':base.uv(original['from'],original['to'],s)} for s in original['faces']}
            result.append(p)
    return result


COLORS={'housing':'#555f65','front':'#555f65','boss':'#555f65','bore':'#202a30',
        'plinth':'#30383d','pressure_plate':'#929b9e','gasket':'#272e33','tie_rod':'#9da6a9',
        'water_loop':'#5d7278','copper':'#aa7952','cell_metal':'#6f7b81'}


def line(client,tex,start,end,color):
    client.tool('paint_with_brush',{'texture_id':'ut_whole_'+tex,
      'coordinates':[{'x':start[0],'y':start[1]},{'x':end[0],'y':end[1]}],
      'brush_settings':{'size':1,'opacity':255,'softness':0,'shape':'square','color':color,
                        'blend_mode':'default','aspect_ratio':0},'connect_strokes':True})


def materials(client,source=None,repaint=False):
    if source:
        for t in source['textures']:client.tool('create_texture',{'name':t['name'],'width':32,'height':32,'data':t['source']})
        return
    client.tool('set_mode',{'mode_id':'paint'})
    for name,color in COLORS.items():
        if repaint:
            client.tool('draw_shape_tool',{'texture_id':'ut_whole_'+name,'shape':'rectangle',
              'start':{'x':0,'y':0},'end':{'x':31,'y':31},'color':color,'opacity':255,'blend_mode':'default'})
        else:client.tool('create_texture',{'name':'ut_whole_'+name,'width':32,'height':32,'fill_color':color})
    for start,end in (((9,9),(22,9)),((9,10),(9,22))):line(client,'boss',start,end,'#7f898e')
    # A small unlit service display below the front boss, never a new big frame.
    client.tool('draw_shape_tool',{'texture_id':'ut_whole_front','shape':'rectangle',
                'start':{'x':20,'y':24},'end':{'x':25,'y':26},'color':'#222d33','opacity':255})
    line(client,'front',(21,25),(23,25),'#748d91')
    # Material edges, not screws, labels or arbitrary marks around every face.
    line(client,'pressure_plate',(0,0),(31,0),'#b5bdbf')
    line(client,'plinth',(0,28),(31,28),'#444e54')
    client.tool('set_mode',{'mode_id':'edit'})


def create(client,phase):
    result=client.tool('create_project',{'name':'UltraTech_Water_Electrolyzer_whole_R1_'+phase,
                                     'format':'java_block' if phase=='bare' else 'free'})
    uri=next(b['uri'] for b in result['content'] if b.get('type')=='resource_link')
    client.tool('trigger_action',{'action':'project_window','confirmDialog':False})
    values={'texture_size':[32,32],'uv_mode':'face_uv'}
    if phase=='bare':values['java_block_version']='1.9.0'
    client.tool('fill_dialog',{'values':json.dumps(values),'confirm':True});return uri


def build(client):
    ps=structure()
    for group in sorted({p['group'] for p in ps}):client.tool('add_group',{'name':group})
    for p in ps:
        client.tool('place_cube',{'elements':[{k:p[k] for k in ('name','from','to')}],
                               'group':p['group'],'faces':False})
        client.tool('set_cube_uv',{'id':p['name'],'box_uv':False,'faces':{
             side:{'texture':'ut_whole_'+p['face_data'][side]['texture'],'uv':p['face_data'][side]['uv']}
             if side in p['face_data'] else {'texture':None} for side in SIDES}})
    return ps


def save(client,uri,stem):
    content=client.call('resources/read',{'uri':uri})['contents'][0]['text']
    (OUT/(stem+'.bbmodel')).write_text(content,encoding='utf-8');return json.loads(content)


def capture(client,name,position,target,zoom=.65):
    r=client.tool('set_camera_angle',{'view':'ut_whole_electrolyzer','position':position,'target':target,
                                    'projection':'orthographic','zoom':zoom,'format':'png'})
    for b in r.get('content',[]):
        if b['type']=='image':(OUT/(name+'.png')).write_bytes(base64.b64decode(b['data']));return
    raise RuntimeError('No viewport capture')


def attach(client):
    directory=boss.network.MODELS
    variant=ROOT/'tmp/conduit-client-audit/cast-port-boss-r3/obj/copper_endpoint_boot_r3_03.obj'
    colors={};current=None
    for line_ in (directory/'materials.mtl').read_text(encoding='ascii').splitlines():
        f=line_.split()
        if f[:1]==['newmtl']:current=f[1]
        if f[:1]==['Kd']:colors[current]=[round(float(v)*255) for v in f[1:]]+[255]
    for material,color in colors.items():client.tool('create_texture',{'name':'fixture_'+material,'width':32,'height':32,'fill_color':color})
    hashes={};fixture=[]
    # Existing real network masks: left elbow, vertical elbow, right elbow, stub.
    for direction,mask in (('north',24),('east',10),('south',40),('west',8)):
        group='fixture_'+direction;client.tool('add_group',{'name':group})
        for path in (directory/f'copper_network_{mask:02d}.obj',variant):
            hashes[str(path.relative_to(ROOT))]=hashlib.sha256(path.read_bytes()).hexdigest()
            verts=[];groups={};current=None
            for line_ in path.read_text(encoding='ascii').splitlines():
                f=line_.split()
                if not f:continue
                if f[0]=='v':
                    p=[float(x)*16 for x in f[1:4]];p[2]-=16;verts.append(transform(p,direction))
                elif f[0]=='usemtl':current=f[1]
                elif f[0]=='f':groups.setdefault(current,[]).append([int(v.split('/')[0])-1 for v in f[1:]])
            for material,faces in groups.items():
                used=sorted({i for face in faces for i in face});mapping={i:j for j,i in enumerate(used)}
                client.tool('place_mesh',{'elements':[{'name':direction+'_'+path.stem+'_'+material,
                          'vertices':[verts[i] for i in used],'faces':[[mapping[i] for i in face] for face in faces]}],
                          'texture':'fixture_'+material,'group':group})
            fixture.append({'direction':direction,'source':str(path.relative_to(ROOT))})
    (OUT/'fixture-sources.json').write_text(json.dumps({'hashes':hashes,'placements':fixture},indent=2)+'\n',encoding='ascii')


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('phase',choices=['bare','connected','recolor']);args=parser.parse_args()
    OUT.mkdir(parents=True,exist_ok=True);client=base.MCP()
    if args.phase=='recolor':
        report=json.loads((OUT/'bare-report.json').read_text());uri=report['project_uri'];uuid=uri.split('/')[-1].replace('.bbmodel','')
        client.tool('risky_eval',{'code':f'(() => {{const p=ModelProject.all.find(p=>p.uuid==={json.dumps(uuid)});if(!p)throw new Error("Owned whole-machine project missing");p.select();return Project.name;}})()'})
        archive=OUT/'blue-palette-R0';archive.mkdir(exist_ok=True)
        for path in OUT.glob('bare*'):
            if path.is_file() and not (archive/path.name).exists():shutil.copyfile(path,archive/path.name)
        if not (archive/'water_electrolyzer.java.json').exists():shutil.copyfile(OUT/'water_electrolyzer.java.json',archive/'water_electrolyzer.java.json')
        before=json.loads(client.call('resources/read',{'uri':uri})['contents'][0]['text'])
        materials(client,repaint=True)
        after=json.loads(client.call('resources/read',{'uri':uri})['contents'][0]['text'])
        assert before['elements']==after['elements'],'Recolor must not alter geometry'
        # Independent surface fix: avoid a coplanar rear contact/control-riser face.
        contact=next(p for p in structure() if p['name']=='rear_dc_collector')
        client.tool('modify_cube',{'id':'rear_dc_collector','to':contact['to']})
        client.tool('set_cube_uv',{'id':'rear_dc_collector','faces':{
          s:{'texture':'ut_whole_'+contact['face_data'][s]['texture'],'uv':contact['face_data'][s]['uv']} for s in contact['faces']}})
        save(client,uri,'bare')
        result=client.tool('export_model',{'codec_id':'java_block','result_format':'embedded'})
        for b in result['content']:
            if b['type']=='resource' and 'text' in b['resource']:(OUT/'water_electrolyzer.java.json').write_text(b['resource']['text'],encoding='utf-8')
        for name,pos in [('front-quarter',[34,28,-40]),('rear-quarter',[-34,28,40]),('front',[0,8,-50])]:
            capture(client,'bare-'+name,pos,[0,8,0])
        report.update({'parts':structure(),'palette':COLORS,'palette_only_geometry_check':True,
                       'separate_surface_fix':'Rear contact top/rear surfaces moved 0.125 units to avoid coplanar overlap; no silhouette redesign.'})
        (OUT/'bare-report.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
        print('PASS: neutral palette applied through MCP; silhouette retained; preview framing corrected')
        return
    uri=create(client,args.phase)
    if args.phase=='bare':materials(client)
    else:materials(client,json.loads((OUT/'bare.bbmodel').read_text(encoding='utf-8')))
    ps=build(client)
    if args.phase=='connected':attach(client)
    model=save(client,uri,args.phase)
    if args.phase=='bare':
        assert model['java_block_version']=='1.9.0'
        r=client.tool('export_model',{'codec_id':'java_block','result_format':'embedded'})
        for b in r['content']:
            if b['type']=='resource' and 'text' in b['resource']:(OUT/'water_electrolyzer.java.json').write_text(b['resource']['text'],encoding='utf-8')
        client.tool('create_offscreen_view',{'id':'ut_whole_electrolyzer','width':1200,'height':1000,'antialias':False,'copy_view':'none'})
    zoom=.65 if args.phase=='bare' else .42
    capture(client,args.phase+'-front-quarter',[34,28,-40],[0,8,0],zoom)
    capture(client,args.phase+'-rear-quarter',[-34,28,40],[0,8,0],zoom)
    capture(client,args.phase+'-front',[0,8,-50],[0,8,0],zoom)
    report={'project_uri':uri,'phase':args.phase,'cubes':len(ps),'declared_cube_faces':sum(len(p['faces']) for p in ps),
            'native_elements':len(model['elements']),'parts':ps,'visible_port_faces':['north','south','east','west'],
            'unrepresented_capability_faces':['up','down'],'scope':'Editor silhouette and assembly study only. Not a production resource replacement.'}
    (OUT/(args.phase+'-report.json')).write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print(json.dumps({k:report[k] for k in ('phase','cubes','declared_cube_faces','native_elements','visible_port_faces','scope')},indent=2))


if __name__=='__main__':main()
