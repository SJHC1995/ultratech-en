"""Native Blockbench material/relief revision of the original port specimen.

No production resources are changed. All pixel painting uses MCP paint tools;
no existing screenshot is repainted or passed off as a Minecraft render.
"""
import argparse
import base64
import importlib.util
import json
from pathlib import Path
import time

ROOT=Path(__file__).resolve().parents[1]
spec=importlib.util.spec_from_file_location('port_base',ROOT/'scripts/build-recessed-port-blockbench-study.py')
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base)
OUT=ROOT/'tmp/conduit-client-audit/recessed-port-material-r2'
base.OUT=OUT
SIDES=base.SIDES

# Separate surfaces, not a single blue tile applied to every cube face.
PALETTE={'cast':'#374b57','machined':'#92a2aa','metal_side':'#71868f',
         'edge':'#9aaab0','inside':'#293c46','liner':'#283a44','cap':'#748991'}


def parts(closed):
    b=base.element
    chassis=[
        b('cast_top_rail',[0,14,0],[16,16,2],'cast',('north','west','east','up','down')),
        b('cast_bottom_rail',[0,0,0],[16,2,2],'cast',('north','west','east','up','down')),
        b('cast_left_rib',[0,2,0],[2,14,2],'cast',('north','west','east')),
        b('cast_right_rib',[14,2,0],[16,14,2],'cast',('north','west','east')),
        b('rear_carrier',[0,0,2],[16,16,3],'cast',('south','west','east','up','down')),
        b('machined_upper_insert',[2,11.5,.5],[14,14,2],'metal_side',('north','down'),{'north':'machined'}),
        b('machined_lower_insert',[2,2,.5],[14,4.5,2],'metal_side',('north','up'),{'north':'machined'}),
        b('machined_left_insert',[2,4.5,.5],[4.5,11.5,2],'metal_side',('north','east'),{'north':'machined'}),
        b('machined_right_insert',[11.5,4.5,.5],[14,11.5,2],'metal_side',('north','west'),{'north':'machined'}),
    ]
    # Keep the already inspected seat, seal and mating plane exactly as-is.
    return chassis+[p for p in base.geometry(closed) if not p['name'].startswith('shell_') and p['name']!='rear_carrier']


def stamp(client,texture,points,color,size=1):
    client.tool('paint_with_brush',{'texture_id':'ut_r2_'+texture,
        'coordinates':[{'x':x,'y':y} for x,y in points],
        'brush_settings':{'size':size,'opacity':255,'softness':0,'shape':'square',
                          'color':color,'blend_mode':'default','aspect_ratio':0},'connect_strokes':False})


def line(client,texture,start,end,color):
    client.tool('paint_with_brush',{'texture_id':'ut_r2_'+texture,
        'coordinates':[{'x':start[0],'y':start[1]},{'x':end[0],'y':end[1]}],
        'brush_settings':{'size':1,'opacity':255,'softness':0,'shape':'square',
                          'color':color,'blend_mode':'default','aspect_ratio':0},'connect_strokes':True})


def rectangle(client,texture,bounds,color):
    x0,y0,x1,y1=bounds
    client.tool('draw_shape_tool',{'texture_id':'ut_r2_'+texture,'shape':'rectangle',
        'start':{'x':x0,'y':y0},'end':{'x':x1,'y':y1},'color':color,'opacity':255,'blend_mode':'default'})


def paint_materials(client,resume_cast=False):
    client.tool('set_mode',{'mode_id':'paint'})
    for name,color in PALETTE.items():
        if name=='cast' and resume_cast:continue
        client.tool('create_texture',{'name':'ut_r2_'+name,'width':32,'height':32,'fill_color':color})
    # Sparse casting marks only on structural rails. No random full-surface noise.
    line(client,'cast',(0,0),(31,0),'#536b77')
    line(client,'cast',(0,31),(31,31),'#253b47')
    rectangle(client,'cast',(0,1,1,29),'#425c6a')
    rectangle(client,'cast',(30,2,31,30),'#2c414d')
    stamp(client,'cast',[(3,8),(28,19),(9,2),(20,29)],'#405865')
    stamp(client,'cast',[(3,9),(28,20),(10,2),(20,30)],'#314753')
    # Cold machined plate: edge finish, four real fixing seats and a lower fold.
    line(client,'machined',(4,4),(27,4),'#bdc8cd')
    line(client,'machined',(4,5),(4,26),'#a6b6be')
    rectangle(client,'machined',(4,26,27,27),'#748a96')
    line(client,'machined',(10,6),(15,6),'#9cacb4')
    line(client,'machined',(17,25),(21,25),'#8198a3')
    for x,y in ((6,6),(25,6),(6,25),(25,25)):
        rectangle(client,'machined',(x-1,y-1,x+1,y+1),'#455d6a')
        line(client,'machined',(x-1,y-1),(x,y-1),'#b4c0c6')
        stamp(client,'machined',[(x,y)],'#263d49')
    # Small, static type stripe on the front insert only. Never duplicated onto sides.
    rectangle(client,'machined',(18,24,21,25),'#b88b43')
    stamp(client,'machined',[(18,24)],'#d1b16e')
    # Contact wear is local to the seat lip, not distributed over the enclosure.
    line(client,'edge',(9,9),(12,9),'#c1cbd0')
    line(client,'edge',(21,22),(22,22),'#718b98')
    stamp(client,'edge',[(10,9),(22,21)],'#a9bbc4')
    # Dust cover: a distinct finish and a recessed pull tab, without text or glow.
    rectangle(client,'cap',(10,10,21,21),'#738892')
    line(client,'cap',(10,10),(21,10),'#a2b4be')
    line(client,'cap',(10,11),(10,21),'#8ca2ae')
    line(client,'cap',(11,21),(21,21),'#536d7b')
    rectangle(client,'cap',(14,14,17,17),'#3d5868')
    line(client,'cap',(14,14),(16,14),'#8ea8b7')
    client.tool('set_mode',{'mode_id':'edit'})


def build_geometry(client,closed):
    client.tool('add_group',{'name':'cast_frame_and_machined_insert'})
    for p in parts(closed):
        client.tool('place_cube',{'elements':[{k:p[k] for k in ('name','from','to')}],
                   'group':'cast_frame_and_machined_insert','faces':False})
        client.tool('set_cube_uv',{'id':p['name'],'box_uv':False,'faces':{
            side:{'texture':'ut_r2_'+p['overrides'].get(side,p['material']),
                  'uv':base.uv(p['from'],p['to'],side)} if side in p['faces'] else {'texture':None}
            for side in SIDES}})


def project_file(client,uri,name):
    content=client.call('resources/read',{'uri':uri})['contents'][0]['text']
    (OUT/(name+'.bbmodel')).write_text(content,encoding='utf-8')
    return json.loads(content)


def capture(client,name,position,target,zoom=.7):
    result=client.tool('set_camera_angle',{'view':'ut_material_r2','position':position,'target':target,
                       'projection':'orthographic','zoom':zoom,'format':'png'})
    for b in result.get('content',[]):
        if b['type']=='image':(OUT/(name+'.png')).write_bytes(base64.b64decode(b['data']));return
    raise RuntimeError('Missing native viewport frame')


def create(client,name,format_id):
    r=client.tool('create_project',{'name':name,'format':format_id})
    uri=next(b['uri'] for b in r['content'] if b.get('type')=='resource_link')
    client.tool('trigger_action',{'action':'project_window','confirmDialog':False})
    values={'texture_size':[32,32],'uv_mode':'face_uv'}
    if format_id=='java_block':values['java_block_version']='1.9.0'
    client.tool('fill_dialog',{'values':json.dumps(values),'confirm':True})
    return uri


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('phase',choices=['closed','connected'])
    parser.add_argument('--resume-empty-project',action='store_true')
    args=parser.parse_args();OUT.mkdir(parents=True,exist_ok=True);client=base.MCP()
    if args.phase=='closed':
        if args.resume_empty_project:
            uri=json.loads((OUT/'closed-project.json').read_text())['uri']
            capability=client.tool('get_capabilities',{})['structuredContent']['project']
            assert capability['uuid'] in uri and capability['counts']['elements']==0
        else:uri=create(client,'UltraTech_port_material_R2_closed','java_block')
        paint_materials(client,resume_cast=args.resume_empty_project)
        build_geometry(client,True);model=project_file(client,uri,'closed')
        assert model['java_block_version']=='1.9.0'
        r=client.tool('export_model',{'codec_id':'java_block','result_format':'embedded'})
        for b in r['content']:
            if b['type']=='resource' and 'text' in b['resource']:
                (OUT/'closed.java.json').write_text(b['resource']['text'],encoding='utf-8')
        client.tool('create_offscreen_view',{'id':'ut_material_r2','width':1100,'height':900,'antialias':False,'copy_view':'none'})
        capture(client,'closed-oblique',[32,24,-38],[8,8,-4.5])
        capture(client,'closed-front',[8,8,-50],[8,8,0])
    else:
        source=json.loads((OUT/'closed.bbmodel').read_text(encoding='utf-8'))
        uri=create(client,'UltraTech_port_material_R2_connected','free')
        for t in source['textures']:
            client.tool('create_texture',{'name':t['name'],'width':32,'height':32,'data':t['source']})
        build_geometry(client,False)
        hashes=base.attach_existing_copper(client)
        (OUT/'copper-source-hashes.json').write_text(json.dumps(hashes,indent=2)+'\n',encoding='ascii')
        model=project_file(client,uri,'connected')
        capture(client,'connected-oblique',[32,24,-38],[8,8,-4.5])
        capture(client,'connected-side',[46,16,-15],[8,8,-4.5])
    (OUT/(args.phase+'-identity.json')).write_text(json.dumps({'uri':uri,'parts':parts(args.phase=='closed')},indent=2)+'\n',encoding='ascii')
    print(json.dumps({'phase':args.phase,'native_elements':len(model['elements']),
          'port_cubes':len(parts(args.phase=='closed')),
          'declared_cube_faces':sum(len(p['faces']) for p in parts(args.phase=='closed')),
          'scope':'Original material/relief specimen; no production resource replacement',
          'output':str(OUT)},indent=2))


if __name__=='__main__':main()
