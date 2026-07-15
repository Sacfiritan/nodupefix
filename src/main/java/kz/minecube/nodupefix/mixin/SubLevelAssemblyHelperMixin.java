package kz.minecube.nodupefix.mixin;

import kz.minecube.nodupefix.AssemblyState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Единая точка сборки/разборки для Sable, Aeronautics и simulated:physics_assembler
// (все зовут SubLevelAssemblyHelper.moveBlocks). Ставим флаг на время метода.
@Mixin(targets = "dev.ryanhcode.sable.api.SubLevelAssemblyHelper", remap = false)
public class SubLevelAssemblyHelperMixin {
    @Inject(method = "moveBlocks(Lnet/minecraft/server/level/ServerLevel;Ldev/ryanhcode/sable/api/SubLevelAssemblyHelper$AssemblyTransform;Ljava/lang/Iterable;)V", at = @At("HEAD"))
    private static void nodupefix$begin(CallbackInfo ci) { AssemblyState.moving = true; }

    @Inject(method = "moveBlocks(Lnet/minecraft/server/level/ServerLevel;Ldev/ryanhcode/sable/api/SubLevelAssemblyHelper$AssemblyTransform;Ljava/lang/Iterable;)V", at = @At("RETURN"))
    private static void nodupefix$end(CallbackInfo ci) { AssemblyState.moving = false; }
}
