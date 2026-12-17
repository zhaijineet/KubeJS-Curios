package net.zhaiji.kubejscurios.mixin;

import dev.latvian.mods.kubejs.server.tag.TagEventJS;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.zhaiji.kubejscurios.kubejs.CurioDataValidator;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = TagEventJS.class, remap = false)
public abstract class TagEventJSMixin {
    public TagWrapper addCurioTag(String slot, Object... items) {
        TagEventJS event = (TagEventJS) (Object) this;
        if (!Registries.ITEM.location().equals(event.getType())) {
            throw new IllegalArgumentException("addCurioTag只能用于ServerEvents.tags('item', ...)事件");
        }
        CurioDataValidator.checkName("槽位", slot);
        if (items == null || items.length == 0) {
            throw new IllegalArgumentException("至少需要一个物品ID或物品标签");
        }
        return event.add(ResourceLocation.fromNamespaceAndPath("curios", slot), items);
    }
}
