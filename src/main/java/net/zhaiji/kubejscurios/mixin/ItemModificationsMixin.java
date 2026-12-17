package net.zhaiji.kubejscurios.mixin;

import dev.latvian.mods.kubejs.item.ItemModificationKubeEvent;
import net.zhaiji.kubejscurios.curios.CapabilityCurios;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ItemModificationKubeEvent.ItemModifications.class, remap = false)
public abstract class ItemModificationsMixin {
    @Unique
    private ItemModificationKubeEvent.ItemModifications kubejs_curios$self() {
        return (ItemModificationKubeEvent.ItemModifications) (Object) this;
    }

    public ItemModificationKubeEvent.ItemModifications setCurioCapability(CapabilityCurios capability) {
        CurioCapabilities.register(kubejs_curios$self()::item, capability, CurioCapabilities.Mode.SET);
        return kubejs_curios$self();
    }

    public ItemModificationKubeEvent.ItemModifications wrapCurioCapability(CapabilityCurios capability) {
        CurioCapabilities.register(kubejs_curios$self()::item, capability, CurioCapabilities.Mode.WRAP);
        return kubejs_curios$self();
    }

    /**
     * @deprecated 使用setCurioCapability。
     */
    @Deprecated
    public void attachCuriosCapability(CapabilityCurios capability) {
        CurioCapabilities.register(kubejs_curios$self()::item, capability, CurioCapabilities.Mode.LEGACY);
    }
}
