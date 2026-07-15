package kz.minecube.nodupefix;

import net.neoforged.fml.loading.LoadingModList;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

// Миксин на класс Sable применяем только если Sable загружен (иначе Mixin падает
// без target-класса). ServerLevelMixin — ванильный, применяется всегда (без Sable
// флаг не встаёт → no-op).
public class NoDupeFixMixinPlugin implements IMixinConfigPlugin {
    private static final boolean SABLE = loaded("sable");

    private static boolean loaded(String id) {
        try { return LoadingModList.get().getMods().stream().anyMatch(m -> id.equals(m.getModId())); }
        catch (Throwable t) { return false; }
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith("SubLevelAssemblyHelperMixin")) return SABLE;
        return true;
    }

    @Override public void onLoad(String p) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> a, Set<String> b) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, org.objectweb.asm.tree.ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, org.objectweb.asm.tree.ClassNode c, String m, IMixinInfo i) {}
}
