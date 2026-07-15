package kz.minecube.nodupefix.mixin;

import kz.minecube.nodupefix.AssemblyState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Пока идёт moveBlocks — гасим любой выброс предмета в мир (дроп при удалении
// оригинала). Копия уже уехала в контрапшен, поэтому дропать нечего. Ловит всё,
// что становится ItemEntity: предметы, монеты Numismatics, любой мод.
@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void nodupefix$noDropDuringAssembly(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (AssemblyState.moving && entity instanceof ItemEntity) cir.setReturnValue(false);
    }
}
