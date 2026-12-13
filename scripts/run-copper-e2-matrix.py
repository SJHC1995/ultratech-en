"""Capture E2 in the existing owned disposable study world, through MC Pilot.

Changes only the bounded test fixture and opt-in development lighting settings.
Screenshots are raw Minecraft framebuffer captures, not generated illustrations.
"""
from pathlib import Path
import importlib.util
import json
import time

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('copper_base', ROOT/'scripts/capture-copper-client-study.py')
base = importlib.util.module_from_spec(spec); spec.loader.exec_module(base)
GAME = base.AUDIT/'game'
OUT = base.AUDIT/'e2'; OUT.mkdir(parents=True,exist_ok=True)


def client_command(command):
    # This MC Pilot version's direct chat.command bypasses Forge client-command
    # interception. Real ChatScreen input takes the correct client-side path.
    base.call('input.key-press',{'key':'t'})
    base.call('input.type',{'text':'/'+command})
    base.call('input.key-press',{'key':'enter'})


def settings(label, ao=False, shade=False, quad='keep', normal=False, smooth=False):
    (GAME/'copper-e2.properties').write_text(f'case={label}\nao_off={str(ao).lower()}\nshade_off={str(shade).lower()}\nquad_ao={quad}\nnormal_diffuse={str(normal).lower()}\nsmooth_sweeps={str(smooth).lower()}\n',encoding='ascii')
    client_command('copper_e2_reload')
    deadline=time.monotonic()+180
    while time.monotonic()<deadline:
        try:
            status=json.loads((GAME/'copper-e2-status.json').read_text())
            if status.get('case')==label:
                if status.get('failure'):raise RuntimeError(status['failure'])
                if status.get('reload_complete'):return status
        except (FileNotFoundError,json.JSONDecodeError):pass
        time.sleep(1)
    raise TimeoutError('E2 reload did not complete: '+label)


def capture(label,lift):
    base.command(f'tp @s 20.0 {64.15+lift} 13.9')
    base.call('look.at',{'x':18.5,'y':64.8+lift,'z':11.95})
    time.sleep(2)
    filename=OUT/f'{label}-{("ground" if lift==0 else "air")}.png'
    base.call('capture.screenshot',{'output':str(filename),'gui':False})
    position=base.call('position.get')
    block=base.call('block.get',{'x':18,'y':64+lift,'z':12})
    assert block['type']=='ultratech:conduit_bundle'
    assert block['properties']['up']=='true' and block['properties']['north']=='true',block
    return {'image':filename.name,'position':position,'block':block}


def main():
    status=base.call('status.all')
    if not status.get('inWorld') or status.get('screen',{}).get('open'):raise RuntimeError('Enter the owned disposable world first')
    base.command('gamemode spectator');base.command('time set noon');base.command('weather clear')
    base.command('gamerule doDaylightCycle false');base.command('gamerule doMobSpawning false')
    base.command('gamerule sendCommandFeedback false');base.command('tp @s 18 67 12')
    # New fixture is separate from previous samples. Do not clear ordinary saves.
    base.command('fill 17 64 10 20 71 14 minecraft:air')
    base.command('fill 17 63 10 20 63 14 minecraft:smooth_quartz')
    tag='{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}'
    for lift in (0,4):
        for x,y,z in [(18,64+lift,12),(18,65+lift,12),(18,64+lift,11)]:
            base.command(f'setblock {x} {y} {z} ultratech:conduit_bundle'+tag)
    time.sleep(1)
    results=[]
    cases=[('native',False,False,'keep'),('ao_off',True,False,'keep'),
           ('shade_off',False,True,'keep'),('both_off',True,True,'keep'),
           ('quad_ao_true',False,False,'true'),('repeat_native_1',False,False,'keep'),
           ('repeat_native_2',False,False,'keep')]
    try:
        for label,ao,shade,quad in cases:
            print('Reloading',label,flush=True)
            initial=settings(label,ao,shade,quad)
            frames=[capture(label,lift) for lift in (0,4)]
            client_command('copper_e2_status')
            final=json.loads((GAME/'copper-e2-status.json').read_text())
            assert final['case']==label and final['reload_complete']
            assert final['cache_lists']==64 and final['quads']==4574
            assert final['smooth_lighting'] and not final['forge_pipeline']
            assert final['outer_ao_false_calls' if ao else 'outer_ao_true_calls']>0
            item={'label':label,'mode':final,'frames':frames}
            results.append(item)
            (OUT/'matrix.json').write_text(json.dumps(results,indent=2)+'\n',encoding='ascii')
            print('Captured',label,'generation',final['generation'],flush=True)
    finally:
        # Baseline settings on disk even if a case fails; do not leave a fullbright
        # diagnostic enabled on the next isolated client start.
        (GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\n',encoding='ascii')
    print('PASS: seven cases, fourteen native frames, two repeat reloads',flush=True)


if __name__=='__main__':main()
