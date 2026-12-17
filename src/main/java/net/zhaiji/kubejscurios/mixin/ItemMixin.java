package net.zhaiji.kubejscurios.mixin;

import net.minecraft.world.item.Item;
import net.zhaiji.kubejscurios.curios.CapabilityCurios;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Unique
    private Item kubejs_curios$self() {
        return (Item) (Object) this;
    }

    public Item setCurioCapability(CapabilityCurios capability) {
        CurioCapabilities.register(this::kubejs_curios$self, capability, CurioCapabilities.Mode.SET);
        return kubejs_curios$self();
    }

    public Item wrapCurioCapability(CapabilityCurios capability) {
        CurioCapabilities.register(this::kubejs_curios$self, capability, CurioCapabilities.Mode.WRAP);
        return kubejs_curios$self();
    }

    /**
     * @deprecated 使用setCurioCapability。
     */
    @Deprecated
    public void attachCuriosCapability(CapabilityCurios capability) {
        CurioCapabilities.register(this::kubejs_curios$self, capability, CurioCapabilities.Mode.LEGACY);
    }
}
