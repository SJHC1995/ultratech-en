"""Regression of round socket selection and real FE transfer in the owned fixture."""
from pathlib import Path
import argparse
import hashlib
import importlib.util
import json
import time

from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
s=importlib.util.spec_from_file_location('machine',ROOT/'scripts/capture-copper-machine-connection.py')
m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
m.OUT=m.e2.base.AUDIT/'endpoint-fix-2026-12-09'


def query_energy():
    history=m.energy_query()
    messages=[json.loads(x['raw']) for x in history['messages'] if 'raw' in x]
    replies=[x for x in messages if x.get('translate')=='commands.data.block.query'
             and x['with'][:3]==['31','66','12']]
    assert replies,history
    return int(replies[-1]['with'][-1]['text']),history


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--disposable-world-confirmed',action='store_true',required=True);p.parse_args()
    assert m.e2.base.call('status.all').get('inWorld')
    assert m.block(31,66,12)['type']=='ultratech:water_electrolyzer'
    assert m.block(25,66,12)['type']=='ultratech:creative_energy_core'
    m.OUT.mkdir(parents=True,exist_ok=True)
    assert not (m.OUT/'evidence.json').exists(),'Preserve earlier evidence'
    source_removed=False
    try:
        m.e2.settings('endpoint_fix',normal=True,smooth=True)
        m.e2.base.command('time set noon')
        frames=[m.capture('fixed-network',(33.5,68.,18.),(28.5,66.5,12.5)),
                m.capture('fixed-endpoint',(29.3,66.0,15.1),(30.9,66.5,12.5)),
                m.capture('fixed-reverse',(32.8,66.1,10.),(30.8,66.5,12.5))]
        m.e2.base.command('setblock 25 66 12 minecraft:air');source_removed=True
        time.sleep(1)
        disconnected=m.block(26,66,12);assert disconnected['properties']['west']=='false'
        frames.append(m.capture('source-disconnected',(24.2,66.,14.8),(26.3,66.5,12.5)))
        m.e2.base.command('data merge block 31 66 12 {energy:0}')
        before,before_reply=query_energy();assert before==0,before
        m.e2.base.command('setblock 25 66 12 ultratech:creative_energy_core');source_removed=False
        time.sleep(5)
        after,after_reply=query_energy();assert after>0,after
        restored=m.block(26,66,12);assert restored['properties']['west']=='true'
        frames.append(m.capture('source-restored',(24.2,66.,14.8),(26.3,66.5,12.5)))
        m.e2.client_command('copper_e2_status');time.sleep(.3)
        mode=json.loads((m.e2.GAME/'copper-e2-status.json').read_text())
        assert mode['case']=='endpoint_fix' and mode['reload_complete'] and not mode['failure']
        assert mode['endpoint_selections']>0 and mode['endpoint_fallbacks']==0
        assert 0<mode['endpoint_cache_entries']<=128
        assert mode['normal_fallbacks']==0 and mode['quads']==4574
        hashes={}
        for frame in frames:
            path=m.OUT/frame['image']
            with Image.open(path) as im:assert im.size==(1920,1080)
            hashes[path.name]=hashlib.sha256(path.read_bytes()).hexdigest()
        result={'mode':mode,'frames':frames,'png_sha256':hashes,'before_fe':before,'after_fe':after,
                'before_reply':before_reply,'after_reply':after_reply,'source_disconnected':disconnected,
                'source_restored':restored,'machine':m.block(31,66,12)}
        (m.OUT/'evidence.json').write_text(json.dumps(result,indent=2)+'\n',encoding='ascii')
        print(f'PASS: endpoint model selections={mode["endpoint_selections"]}, fallbacks=0, FE {before}->{after}',flush=True)
    finally:
        if source_removed:m.e2.base.command('setblock 25 66 12 ultratech:creative_energy_core')
        m.e2.base.command('gamerule sendCommandFeedback false')
        (m.e2.GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\nnormal_diffuse=false\nsmooth_sweeps=false\n',encoding='ascii')


if __name__=='__main__':main()
