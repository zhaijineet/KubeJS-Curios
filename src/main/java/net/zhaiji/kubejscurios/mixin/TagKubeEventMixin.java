package net.zhaiji.kubejscurios.mixin;

import dev.latvian.mods.kubejs.server.tag.TagKubeEvent;
import dev.latvian.mods.kubejs.server.tag.TagWrapper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.zhaiji.kubejscurios.kubejs.CurioDataValidator;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = TagKubeEvent.class, remap = false)
public abstract class TagKubeEventMixin {
    public TagWrapper addCurioTag(String slot, Object... items) {
        TagKubeEvent event = (TagKubeEvent) (Object) this;
        if (!Registries.ITEM.identifier().equals(event.getType())) {
            throw new IllegalArgumentException("addCurioTag只能用于ServerEvents.tags('item', ...)事件");
        }
        CurioDataValidator.checkName("槽位", slot);
        if (items == null || items.length == 0) {
            throw new IllegalArgumentException("至少需要一个物品ID或物品标签");
        }
        return event.add(Identifier.fromNamespaceAndPath("curios", slot), items);
    }
}
