package net.zhaiji.kubejscurios.curios;

import net.minecraft.world.item.Item;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEventJS;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEvents;
import net.zhaiji.kubejscurios.mixin.CuriosRendererRegistryAccessor;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 追踪客户端脚本触及的Curios渲染器条目，重载前只恢复仍由脚本控制的条目。
 */
public final class ScriptRenderers {
    private static final Map<Item, TrackedRenderer> TRACKED = new HashMap<>();

    private ScriptRenderers() {
    }

    public static void register(Item item, Consumer<CurioRenderer.RenderContext> renderer) {
        Supplier<ICurioRenderer> provider = () -> new CurioRenderer(renderer);
        track(item).provider = provider;
        CuriosRendererRegistryAccessor.getRegisteredRenderers().put(item, provider);
        CuriosRendererRegistryAccessor.getLoadedRenderers().put(item, provider.get());
    }

    public static void remove(Item item) {
        track(item).provider = null;
        CuriosRendererRegistryAccessor.getRegisteredRenderers().remove(item);
        CuriosRendererRegistryAccessor.getLoadedRenderers().remove(item);
    }

    public static void reload() {
        restore();
        KubeJSCuriosEvents.REGISTER_RENDERER.post(new KubeJSCuriosEventJS.registerRenderer());
    }

    private static TrackedRenderer track(Item item) {
        return TRACKED.computeIfAbsent(item, key -> new TrackedRenderer(CuriosRendererRegistryAccessor.getRegisteredRenderers().get(key)));
    }

    private static void restore() {
        if (TRACKED.isEmpty()) {
            return;
        }

        Map<Item, Supplier<ICurioRenderer>> registry = CuriosRendererRegistryAccessor.getRegisteredRenderers();
        Map<Item, ICurioRenderer> renderers = CuriosRendererRegistryAccessor.getLoadedRenderers();

        for (Map.Entry<Item, TrackedRenderer> entry : TRACKED.entrySet()) {
            Item item = entry.getKey();
            TrackedRenderer tracked = entry.getValue();

            if (!tracked.isAppliedTo(registry, item)) {
                continue;
            }

            if (tracked.original == null) {
                registry.remove(item);
                renderers.remove(item);
            } else {
                registry.put(item, tracked.original);
                renderers.put(item, tracked.original.get());
            }
        }

        TRACKED.clear();
    }

    private static final class TrackedRenderer {
        private final Supplier<ICurioRenderer> original;
        private Supplier<ICurioRenderer> provider;

        private TrackedRenderer(Supplier<ICurioRenderer> original) {
            this.original = original;
        }

        private boolean isAppliedTo(Map<Item, Supplier<ICurioRenderer>> registry, Item item) {
            return provider == null ? !registry.containsKey(item) : registry.get(item) == provider;
        }
    }
}
