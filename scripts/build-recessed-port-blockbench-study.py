"""Original recessed energy-port study built through Blockbench MCP.

Outputs stay in tmp. This does not alter models, registries or gameplay.
The connected fixture later reads the existing copper OBJ study, not Mek art.
"""
import argparse
import base64
import hashlib
import io
import json
from pathlib import Path

from PIL import Image, ImageDraw
import requests

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'tmp/conduit-client-audit/recessed-port-bb-study'
SIDES=('north','south','west','east','up','down')


class MCP:
    def __init__(self):
        self.http=requests.Session(); self.http.trust_env=False
        self.headers={'Accept':'application/json, text/event-stream','Content-Type':'application/json'}
        self.seq=0
        result=self.call('initialize',{'protocolVersion':'2025-03-26','capabilities':{},
                         'clientInfo':{'name':'ultratech-port-study','version':'1.0'}})
        self.headers['MCP-Protocol-Version']=result['protocolVersion']
        self.call('notifications/initialized',notification=True)
    def call(self,method,params=None,notification=False):
        self.seq+=1; payload={'jsonrpc':'2.0','method':method,'params':params or {}}
        if not notification:payload['id']=self.seq
        with self.http.post('http://127.0.0.1:3000/bb-mcp',json=payload,headers=self.headers,
                            timeout=(3,45),stream=True) as response:
            response.raise_for_status()
            if response.headers.get('Mcp-Session-Id'):self.headers['Mcp-Session-Id']=response.headers['Mcp-Session-Id']
            if response.status_code==202:return None
            if 'text/event-stream' in response.headers.get('Content-Type',''):
                for line in response.iter_lines(chunk_size=1):
                    if line.startswith(b'data:'):
                        message=json.loads(line[5:])
                        if message.get('id')==payload.get('id'):break
                else:raise RuntimeError('No matching MCP event')
            else:message=response.json()
        if 'error' in message:raise RuntimeError(message['error'])
        return message.get('result')
    def tool(self,name,args):
        result=self.call('tools/call',{'name':name,'arguments':args})
        if result.get('isError'):raise RuntimeError((name,result))
        with (OUT/'mcp-actions.jsonl').open('a',encoding='ascii') as log:
            log.write(json.dumps({'tool':name,'argument_keys':list(args),'success':True})+'\n')
        return result


def textures():
    result={}
    for name,color in {'panel':'#6c8491','edge':'#97a9af','inside':'#374953',
                       'liner':'#3e505a','cap':'#697e88','contact':'#b7824f'}.items():
        image=Image.new('RGBA',(32,32),color);d=ImageDraw.Draw(image)
        if name=='panel':
            # One continuous sheet; no nested frame painted on each sub-cube.
            d.line((0,0,31,0),fill='#93a6ae');d.line((31,1,31,31),fill='#4d6470')
            d.line((1,31,30,31),fill='#4d6470')
            for x,y in ((4,4),(26,26)):
                d.rectangle((x,y,x+1,y+1),fill='#354c58');d.point((x,y),fill='#a6b5bb')
            d.rectangle((25,20,26,21),fill='#ba965b')
            for x,y in ((7,6),(24,7),(5,25)):
                d.line((x,y,x+2,y),fill='#728a96')
        elif name=='cap':
            # The atlas island is the actual 12x12-texel dust cap.
            d.line((10,10,21,10),fill='#98aab1')
            d.line((10,11,10,21),fill='#7e949f')
            d.line((11,21,21,21),fill='#4a626e')
            d.line((21,11,21,20),fill='#4a626e')
            d.line((15,13,15,18),fill='#405660')
            d.line((16,13,16,18),fill='#8196a0')
        elif name=='inside':
            d.rectangle((10,10,21,21),fill='#293e49')
        result[name]=image
        image.save(OUT/(name+'.png'))
    return result


def element(name,a,b,material,faces=None,overrides=None):
    return {'name':name,'from':a,'to':b,'material':material,
            'faces':list(faces) if faces else list(SIDES),'overrides':overrides or {}}


def geometry(closed):
    parts=[
        element('shell_upper',[0,11.5,0],[16,16,2],'panel',('north','west','east','up','down')),
        element('shell_lower',[0,0,0],[16,4.5,2],'panel',('north','west','east','up','down')),
        element('shell_left',[0,4.5,0],[4.5,11.5,2],'panel',('north','west','east')),
        element('shell_right',[11.5,4.5,0],[16,11.5,2],'panel',('north','west','east')),
        element('rear_carrier',[0,0,2],[16,16,3],'panel',('south','west','east','up','down')),
        element('seat_left',[4.5,4.5,.125],[5,11.5,1.25],'edge',('north','east')),
        element('seat_right',[11,4.5,.125],[11.5,11.5,1.25],'edge',('north','west')),
        element('seat_upper',[5,11,.125],[11,11.5,1.25],'edge',('north','down')),
        element('seat_lower',[5,4.5,.125],[11,5,1.25],'edge',('north','up')),
        element('receiver_seal_left',[5,5,0],[5.75,11,1.75],'liner',('north','east')),
        element('receiver_seal_right',[10.25,5,0],[11,11,1.75],'liner',('north','west')),
        element('receiver_seal_upper',[5.75,10.25,0],[10.25,11,1.75],'liner',('north','down')),
        element('receiver_seal_lower',[5.75,5,0],[10.25,5.75,1.75],'liner',('north','up')),
        element('receptacle_floor',[5,5,1.75],[11,11,2],'inside',('north',)),
    ]
    if closed:parts.append(element('static_dust_cap',[5,5,.875],[11,11,1],'cap',('north',)))
    return parts


def uv(a,b,side):
    x0,y0,z0=a;x1,y1,z1=b
    bounds={'north':[16-x1,16-y1,16-x0,16-y0], 'south':[x0,16-y1,x1,16-y0],
            'west':[z0,16-y1,z1,16-y0], 'east':[16-z1,16-y1,16-z0,16-y0],
            'up':[x0,z0,x1,z1], 'down':[x0,16-z1,x1,16-z0]}[side]
    return [value*2 for value in bounds]


def build_cubes(client,closed):
    for name,image in textures().items():
        data=io.BytesIO();image.save(data,format='PNG')
        client.tool('create_texture',{'name':'ut_port_'+name,'width':32,'height':32,
                    'data':'data:image/png;base64,'+base64.b64encode(data.getvalue()).decode('ascii')})
    client.tool('add_group',{'name':'original_port_seat'})
    parts=geometry(closed)
    for part in parts:
        client.tool('place_cube',{'elements':[{k:part[k] for k in ('name','from','to')}],
                                  'group':'original_port_seat','faces':False})
        client.tool('set_cube_uv',{'id':part['name'],'box_uv':False,'faces':{
            side:{'texture':'ut_port_'+part['overrides'].get(side,part['material']),
                  'uv':uv(part['from'],part['to'],side)} if side in part['faces'] else {'texture':None}
            for side in SIDES}})
    return parts


def save_project(client,uri,stem):
    project=client.call('resources/read',{'uri':uri})['contents'][0]['text']
    (OUT/(stem+'.bbmodel')).write_text(project,encoding='utf-8')
    return json.loads(project)


def snapshot(client,filename,position,target=(8,8,0),zoom=.65):
    r=client.tool('set_camera_angle',{'view':'ut_port_inspection','position':position,'target':list(target),
                 'projection':'orthographic','zoom':zoom,'format':'png'})
    for b in r.get('content',[]):
        if b['type']=='image':(OUT/filename).write_bytes(base64.b64decode(b['data']));return
    raise RuntimeError('Missing viewport frame')


def attach_existing_copper(client):
    """Import the real dev OBJ shapes, retaining their geometry and palette."""
    models=ROOT/'tmp/conduit-client-audit/game/resourcepacks/copper-shape-study-v2/assets/ultratech_cable_study/models/block'
    colors={};name=None
    for line in (models/'materials.mtl').read_text(encoding='ascii').splitlines():
        if line.startswith('newmtl '):name=line.split()[1]
        elif line.startswith('Kd '):colors[name]=[round(float(v)*255) for v in line.split()[1:]]+[255]
    client.tool('add_group',{'name':'existing_copper_conduit_fixture'})
    hashes={}
    for filename in ('copper_network_08.obj','copper_endpoint_03.obj'):
        path=models/filename;hashes[filename]=hashlib.sha256(path.read_bytes()).hexdigest()
        vertices=[];groups={};material=None
        for line in path.read_text(encoding='ascii').splitlines():
            fields=line.split()
            if not fields:continue
            if fields[0]=='v':
                v=[float(x)*16 for x in fields[1:4]];v[2]-=16;vertices.append(v)
            elif fields[0]=='usemtl':material=fields[1]
            elif fields[0]=='f':groups.setdefault(material,[]).append([int(x.split('/')[0])-1 for x in fields[1:]])
        for material,faces in groups.items():
            used=sorted({v for f in faces for v in f});indices={v:i for i,v in enumerate(used)}
            tex='existing_copper_'+material
            client.tool('create_texture',{'name':tex+'_'+path.stem,'width':32,'height':32,'fill_color':colors[material]})
            client.tool('place_mesh',{'elements':[{'name':path.stem+'_'+material,
                        'vertices':[vertices[v] for v in used],
                        'faces':[[indices[v] for v in f] for f in faces]}],
                        'group':'existing_copper_conduit_fixture','texture':tex+'_'+path.stem})
    return hashes


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('phase',choices=['port','connected','attach'])
    args=parser.parse_args();OUT.mkdir(parents=True,exist_ok=True)
    client=MCP()
    if args.phase=='attach':
        identity=json.loads((OUT/'connected-identity.json').read_text(encoding='ascii'))
        active=client.tool('get_project_info',{})
        assert identity['project_uri'].split('/')[-1].replace('.bbmodel','') in json.dumps(active), 'Select the owned connected port specimen first'
        capability=client.tool('get_capabilities',{})['structuredContent']
        assert capability['project']['counts']['meshes']==0, 'Copper fixture already attached; do not duplicate it'
        hashes=attach_existing_copper(client)
        save_project(client,identity['project_uri'],'connected')
        snapshot(client,'connected-oblique.png',[32,24,-38],target=(8,8,-4.5),zoom=.6)
        snapshot(client,'connected-side.png',[46,16,-15],target=(8,8,-4.5),zoom=.6)
        (OUT/'copper-source-hashes.json').write_text(json.dumps(hashes,indent=2)+'\n',encoding='ascii')
        print('PASS: actual copper body and socket OBJ geometry imported through MCP; no transport changes')
        return
    created=client.tool('create_project',{'name':'UltraTech_recessed_port_'+args.phase,
                                       'format':'java_block' if args.phase=='port' else 'free'})
    uri=next(b['uri'] for b in created['content'] if b.get('type')=='resource_link')
    client.tool('trigger_action',{'action':'project_window','confirmDialog':False})
    values={'texture_size':[32,32],'uv_mode':'face_uv'}
    if args.phase=='port':values['java_block_version']='1.9.0'
    client.tool('fill_dialog',{'values':json.dumps(values),'confirm':True})
    parts=build_cubes(client,closed=args.phase=='port')
    project=save_project(client,uri,args.phase)
    assert len(project['elements'])==len(parts)
    if args.phase=='port':
        assert project['java_block_version']=='1.9.0'
        r=client.tool('export_model',{'codec_id':'java_block','result_format':'embedded'})
        for b in r['content']:
            if b['type']=='resource' and 'text' in b['resource']:
                model=json.loads(b['resource']['text'])
                assert model['format_version']=='1.9.0' and len(model['elements'])==len(parts)
                (OUT/'port.java.json').write_text(b['resource']['text'],encoding='utf-8')
    (OUT/(args.phase+'-identity.json')).write_text(json.dumps({'project_uri':uri,'parts':parts},indent=2)+'\n',encoding='ascii')
    tools=client.call('tools/list')
    (OUT/(args.phase+'-tools.json')).write_text(json.dumps(tools,indent=2)+'\n',encoding='utf-8')
    if args.phase=='port':
        client.tool('create_offscreen_view',{'id':'ut_port_inspection','width':1100,'height':900,'antialias':False,'copy_view':'none'})
        snapshot(client,'port-oblique.png',[26,20,-35])
        snapshot(client,'port-front.png',[8,8,-50])
    print(json.dumps({'phase':args.phase,'cubes':len(parts),'declared_faces':sum(len(p['faces']) for p in parts),
                      'scope':'Original port-seat specimen, not a whole machine or runtime implementation',
                      'metal_seat_opening':6,'receiver_seal_opening':4.5,
                      'existing_socket_max_diameter':5.2,
                      'output':str(OUT)},indent=2),flush=True)


if __name__=='__main__':main()
