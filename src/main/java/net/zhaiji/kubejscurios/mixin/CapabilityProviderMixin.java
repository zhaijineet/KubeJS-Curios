package net.zhaiji.kubejscurios.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import net.zhaiji.kubejscurios.curios.CurioCapabilityCache;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosCapability;

@Mixin(value = CapabilityProvider.class, remap = false)
public abstract class CapabilityProviderMixin {
    @Shadow private boolean valid;
    @Unique private CurioCapabilityCache kubejs_curios$cache;

    // 保留Forge选择的提供器，避免与直接附加curios:item的模组重复注册。
    @Inject(
            method = "getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/core/Direction;)Lnet/minecraftforge/common/util/LazyOptional;",
            at = @At("RETURN"),
            cancellable = true
    )
    public <T> void kubejs_curios$getCapability(Capability<T> capability, @Nullable Direction side, CallbackInfoReturnable<LazyOptional<T>> cir) {
        if (!valid || !((Object) this instanceof ItemStack stack) || capability != CuriosCapability.ITEM) return;
        var layers = CurioCapabilities.get(stack);
        if (layers == null) return;
        if (kubejs_curios$cache == null) kubejs_curios$cache = new CurioCapabilityCache();
        cir.setReturnValue(kubejs_curios$cache.get(stack, cir.getReturnValue().cast(), layers).cast());
    }

    @Inject(
            method = "invalidateCaps()V",
            at = @At("HEAD")
    )
    public void kubejs_curios$invalidateCaps(CallbackInfo ci) {
        if (kubejs_curios$cache != null) {
            kubejs_curios$cache.invalidate();
            kubejs_curios$cache = null;
        }
    }
}
