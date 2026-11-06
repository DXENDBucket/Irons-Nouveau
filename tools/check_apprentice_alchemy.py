"""Validate the two native potion APIs and final optional/vanilla mixin packaging."""
import argparse,json,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser()
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args();root=Path(__file__).resolve().parent.parent;forge=a.platform=='forge'
native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar')
def code(cls):
    return subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+cls],check=True,capture_output=True,text=True,encoding='utf8').stdout
phial=code('spell.compoundphial.CompoundPhial')
for token in ['getDamage','getSplashRadius']:assert token in phial,token
payload=code('spell.compoundphial.CompoundPhialProjectileEntity')
for token in ['onImpact','getSplashDamageScale','distanceToBoundingBox','setSplashRadius','POTION_COLOR','BURST_RADIUS','spawnPotionBurst']:assert token in payload,token
for token in (['m_5790_','m_8060_'] if forge else ['onHitEntity','onHitBlock']):assert token in payload,token
extract=code('spell.extract.Extract')
assert 'getAmplify' in extract
flask=code('item.flask.AbstractPotionFlaskItem')
for token in ['canExtractOneDose','createExtractedPotionForThrow','getStoredDoseConsumptionCount','copyAfterExtractingDoses','matchesStoredItem','copyWithAddedDoses']:assert token in flask,token
assert 'extends net.minecraft.world.entity.projectile.ThrownPotion' in code('spell.extract.ExtractPotionProjectileEntity')
mixins=['ApprenticePhialAccess','ApprenticeExtractAccess','AlchemyProjectileAccess','ApprenticeAlchemyStateMixin','AlchemyThrowableTickMixin','ApprenticePhialImpactMixin','AlchemyThrownPotionMixin']
with zipfile.ZipFile(a.artifact) as z:
    assert z.testzip() is None;names=set(z.namelist());config=json.loads(z.read('irons_nouveau.mixins.json'))
    for cls in mixins:
        assert cls in config['mixins']
        blob=z.read('dev/ironsnouveau/mixin/'+cls+'.class')
        if cls.startswith('Apprentice'):assert b'org/spongepowered/asm/mixin/Pseudo' in blob
    # Vanilla hooks and their state types must never load optional native classes just to tick a snowball.
    for cls in ['AlchemyProjectileAccess','AlchemyThrowableTickMixin','AlchemyThrownPotionMixin']:
        assert b'jp/aquafactory/' not in z.read('dev/ironsnouveau/mixin/'+cls+'.class')
    for cls in ['AlchemyBinding','AlchemyProjectileState','AlchemyTrajectory']:
        assert b'jp/aquafactory/' not in z.read('dev/ironsnouveau/compat/apprentice/'+cls+'.class')
    if config.get('refmap'):
        assert config['refmap'] in names
        if forge:
            maps=json.loads(z.read(config['refmap']))['mappings']
            for cls,token in [('AlchemyProjectileAccess','onHit'),('AlchemyThrowableTickMixin','tick'),('AlchemyThrownPotionMixin','makeAreaOfEffectCloud')]:
                entry=maps['dev/ironsnouveau/mixin/'+cls]
                assert any(token in key and 'm_' in value for key,value in entry.items()),(cls,entry)
    for cls in config['mixins']+config.get('client',[]):assert (config['package']+'.'+cls).replace('.','/')+'.class' in names
    for locale in ['zh_cn','en_us']:
        lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))
        for key in ['compound_phial','extract','extract.projectile.name','extract.projectile.description']:assert lang['irons_nouveau.apprentice.'+key]
    for spell in ['compound_phial','extract','extract_projectile']:
        assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))['tags']
    assert b'apprenticecodex:alchemists_flask' in z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
    for path in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert path in names
    assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'ApprenticeAlchemyGameTests' in n or 'AlchemyAbsenceGameTests' in n for n in names)
print(json.dumps({'platform':a.platform,'nativeHooksAndFinalResources':'PASS'}))
