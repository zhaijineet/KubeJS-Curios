package net.zhaiji.kubejscurios.mixin;

import dev.latvian.mods.kubejs.util.UtilsJS;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = UtilsJS.class, remap = false)
public abstract class UtilsJSMixin {
    @Inject(
            method = "postModificationEvents()V",
            at = @At("RETURN")
    )
    private static void kubejs_curios$postModificationEvents(CallbackInfo ci) {
        CurioCapabilities.load();
    }
}
