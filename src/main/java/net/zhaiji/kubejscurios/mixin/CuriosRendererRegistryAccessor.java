package net.zhaiji.kubejscurios.mixin;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.impl.CuriosClientExtensions;

import java.util.Map;
import java.util.function.Supplier;

/**
 * 访问Curios客户端扩展里的渲染器注册表和已加载渲染器表。
 */
@Mixin(value = CuriosClientExtensions.class, remap = false)
public interface CuriosRendererRegistryAccessor {
    @Accessor("REGISTERED_RENDERERS")
    public static Map<Item, Supplier<ICurioRenderer>> getRegisteredRenderers() {
        throw new RuntimeException();
    }

    @Accessor("LOADED_RENDERERS")
    public static Map<Item, ICurioRenderer> getLoadedRenderers() {
        throw new RuntimeException();
    }
}
