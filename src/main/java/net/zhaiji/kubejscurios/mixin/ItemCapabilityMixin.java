package net.zhaiji.kubejscurios.mixin;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.type.capability.ICurio;

@Mixin(value = ItemCapability.class, remap = false)
public abstract class ItemCapabilityMixin {
    @Inject(
            method = "getCapability(Lnet/minecraft/world/item/ItemStack;Ljava/lang/Object;)Ljava/lang/Object;",
            at = @At("RETURN"),
            cancellable = true
    )
    public void kubejs_curios$getCapability(ItemStack stack, Object context, CallbackInfoReturnable<Object> cir) {
        if ((Object) this != CuriosCapability.ITEM) return;
        var layers = CurioCapabilities.get(stack);
        if (layers == null) return;
        cir.setReturnValue(CurioCapabilities.apply(stack, (ICurio) cir.getReturnValue(), layers));
    }
}
