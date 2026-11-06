"""Verify native machine APIs, mapped invocation hooks and the final distributable resources."""
import argparse
import json
from pathlib import Path
import subprocess
import zipfile

p=argparse.ArgumentParser()
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args()
root=Path(__file__).resolve().parent.parent
forge=a.platform=='forge'
native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar')
cache={}


def code(cls):
    if cls not in cache:
        cache[cls]=subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),
                                   'jp.aquafactory.apprenticecodex.'+cls],check=True,capture_output=True,
                                  text=True,encoding='utf8').stdout
    return cache[cls]


checks={
    'spell.tinylumberjack.TinyLumberjack':['getDamage','getBreakSpeed','getReachSpeed'],
    'spell.worldflatter.WorldFlatter':['getDamage','getBreakSpeed','getEntityRange','getPenetratedArmorAmplifier'],
    'spell.grindrunner.GrindRunner':['getDamage','getGrindItemPerSecond','getLaunchSpeed','findSummonGroundPosition','resolveSummonBasePosition'],
    'spell.tinylumberjack.TinyLumberjackSawEntity':['tickOnServer','getStandbyPosition','moveToTarget','countConnectedLogs','TinyLumberjackJobManager.submit','SAW_STOP','onClientRemoval'],
    'spell.worldflatter.WorldFlatterDrillEntity':['tickOnServer','getStandbyPosition','handleCombatTarget','getOwnerLookFallback','PENETRATED_ARMOR','breakBlockByPlayerHands','onClientRemoval'],
    'spell.grindrunner.GrindRunnerWheelEntity':['tickOnServer','getStandbyPosition','setSummonSettings','setLaunchSettings','setLaunchSustainTicks','tickLaunched','setAnimationSpeed','GrindRunnerRecipe','CreateExposedItemProcessingBridge.processBlocks','onClientRemoval'],
    'spell.tinylumberjack.TinyLumberjackJob':['tick','enqueueLogNeighbors','processLeaves','enqueueLeaf','starter;','complete;'],
}
for cls,tokens in checks.items():
    for token in tokens:
        expected='m_142036_' if forge and token=='onClientRemoval' else token
        assert expected in code(cls),(cls,expected)
assert '(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/Optional;' in code('spell.grindrunner.GrindRunner')
assert '(Lnet/minecraft/core/BlockPos;ILnet/minecraft/server/level/ServerPlayer;)V' in code('spell.tinylumberjack.TinyLumberjackJob')
mixins=['ApprenticeSawAccess','ApprenticeDrillAccess','ApprenticeWheelAccess','ApprenticeWheelPlacementMixin',
        'ApprenticeMachineMixin','ApprenticeSawPoseMixin','ApprenticeDrillPoseMixin','ApprenticeTreeJobMixin','ApprenticeSawLoadedMixin']
with zipfile.ZipFile(a.artifact) as z:
    assert z.testzip() is None
    names=set(z.namelist())
    config=json.loads(z.read('irons_nouveau.mixins.json'))
    for cls in mixins:
        assert cls in config['mixins']
        assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+cls+'.class')
    for cls in config['mixins']+config.get('client',[]):
        assert (config['package']+'.'+cls).replace('.','/')+'.class' in names
    for spell in ['tiny_lumberjack','world_flatter','grind_runner']:
        for locale in ['zh_cn','en_us']:
            assert json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))['irons_nouveau.apprentice.'+spell]
        tags=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))['tags']
        for tag in ['attack','utility','channeling','receiver_self','receiver_enemy']:
            assert 'ars_conflux:'+tag in tags
    if config.get('refmap'):
        assert config['refmap'] in names
        maps=json.loads(z.read(config['refmap']))['mappings']
        if forge:
            for cls,token in [('ApprenticeSawPoseMixin','getYRot'),('ApprenticeDrillPoseMixin','getViewVector'),
                              ('ApprenticeTreeJobMixin','getBlockState'),('ApprenticeSawLoadedMixin','getBlockState')]:
                entry=maps['dev/ironsnouveau/mixin/'+cls]
                assert any(token in key and 'm_' in value for key,value in entry.items()),(cls,entry)
    for path in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:
        assert path in names
    assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/'))
                   or 'ApprenticeMachinesGameTests' in n for n in names)
print(json.dumps({'platform':a.platform,'nativeHooksAndFinalResources':'PASS'}))
