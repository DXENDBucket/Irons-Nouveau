"""Check celestial optional hooks, Forge selectors and final resources without launching Minecraft."""
import argparse, json, re, subprocess, zipfile
from pathlib import Path

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--platform',choices=['forge','neoforge'],required=True)
    parser.add_argument('--artifact',type=Path,required=True)
    parser.add_argument('--javap',default='javap')
    args=parser.parse_args();root=Path(__file__).resolve().parent.parent
    native=root/('forge/libs/apprentice-codex-forge1201.jar' if args.platform=='forge' else 'libs/apprentice-codex.jar')
    def code(cls):
        return subprocess.run([args.javap,'-p','-s','-c','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+cls],check=True,capture_output=True,text=True,encoding='utf8').stdout
    for cls in ['spell.illuminatestellar.IlluminateStellar','spell.uniteluna.UniteLuna']:
        assert 'getDamage(int, net.minecraft.world.entity.LivingEntity)' in code(cls),cls
    star=code('spell.illuminatestellar.IlluminateStellarStarEntity');moon=code('spell.uniteluna.UniteLunaMoonEntity')
    for cls,methods in [(star,['tickServer','onAntiMagic','setDriftProfile','setFallbackTarget','pickLaunchTarget','makeSpawnCheckAabb']),(moon,['tickServer','onAntiMagic','setDamage','shoot','explodeByAntiMagic','reboundFromFloor'])]:
        for method in methods: assert re.search(r'\b'+method+r'\(',cls),method
    combat=code('utility.CombatTools');assert 'isValidCombatTarget(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity)' in combat
    look='m_20154_' if args.platform=='forge' else 'getLookAngle';eye='m_146892_' if args.platform=='forge' else 'getEyePosition'
    for method in [look,eye]:assert 'net/minecraft/world/entity/LivingEntity.'+method+':()Lnet/minecraft/world/phys/Vec3;' in star,method
    names={'illuminate_stellar':'星辉闪耀','unite_luna':'融月之力'}
    with zipfile.ZipFile(native) as z:
        lang=json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
        for spell,name in names.items():
            assert lang['spell.apprenticecodex.'+spell]==name
            assert 'item.apprenticecodex.'+spell+'_staff' in lang
            assert 'assets/apprenticecodex/textures/gui/spell_icons/'+spell+'.png' in z.namelist()
    with zipfile.ZipFile(args.artifact) as z:
        assert z.testzip() is None
        files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
        if cfg.get('refmap'):assert cfg['refmap'] in files
        for mixin in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+mixin).replace('.','/')+'.class' in files,mixin
        facing=z.read('dev/ironsnouveau/mixin/ApprenticeStellarFacingMixin.class')
        for method in [look,eye]:assert method.encode() in facing
        targets=z.read('dev/ironsnouveau/mixin/ApprenticeCelestialTargetsMixin.class')
        assert b'isValidCombatTarget(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z' in targets
        for resource in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert resource in files
        for spell in names:
            assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))['tags']
            for locale in ['en_us','zh_cn']:
                lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))
                assert lang['irons_nouveau.apprentice.'+spell];assert 'spell.apprenticecodex.'+spell not in lang
        resources=z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
        assert b'_staff' in resources and b'illuminate_stellar' in resources and b'unite_luna' in resources
        assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) for n in files)
        assert not any('ApprenticeCelestialCases' in n or 'ApprenticeCelestialGameTests' in n for n in files)
    print(json.dumps({'platform':args.platform,'nativeSignaturesAndMappedSelectors':'PASS','resourcesRefmapRecipes':'PASS','noUpstreamOrTestContent':'PASS','runtime':'NOT RUN'}))
if __name__=='__main__':main()
