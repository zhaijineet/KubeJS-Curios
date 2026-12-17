package net.zhaiji.kubejscurios.mixin;

import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.zhaiji.kubejscurios.curios.CapabilityCurios;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ItemBuilder.class, remap = false)
public abstract class ItemBuilderMixin {
    @Unique
    private ItemBuilder kubejs_curios$self() {
        return (ItemBuilder) (Object) this;
    }

    public ItemBuilder setCurioCapability(CapabilityCurios capability) {
        CurioCapabilities.register(kubejs_curios$self(), capability, CurioCapabilities.Mode.SET);
        return kubejs_curios$self();
    }

    public ItemBuilder wrapCurioCapability(CapabilityCurios capability) {
        CurioCapabilities.register(kubejs_curios$self(), capability, CurioCapabilities.Mode.WRAP);
        return kubejs_curios$self();
    }

    /**
     * @deprecated 使用setCurioCapability。
     */
    @Deprecated
    public ItemBuilder attachCuriosCapability(CapabilityCurios capability) {
        CurioCapabilities.register(kubejs_curios$self(), capability, CurioCapabilities.Mode.LEGACY);
        return kubejs_curios$self();
    }
}
