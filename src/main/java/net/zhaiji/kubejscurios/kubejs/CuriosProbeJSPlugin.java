package net.zhaiji.kubejscurios.kubejs;

import moe.wolfgirl.probejs.plugin.ProbeJSPlugin;
import moe.wolfgirl.probejs.snippet.SnippetRegisterer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import top.theillusivec4.curios.api.CuriosSlotTypes;

// TODO: ProbeJS支持26.1.2后核对片段接口，再启用编译和插件注册。
public final class CuriosProbeJSPlugin extends ProbeJSPlugin {
    @Override
    public void addSnippets(SnippetRegisterer snippets) {
        boolean useClientSlots = ServerLifecycleHooks.getCurrentServer() == null;
        var slots = CuriosSlotTypes.getSlotTypes(useClientSlots).keySet();
        if (!slots.isEmpty()) {
            snippets.snippet("kubejs_curios:slots").prefix("@CurioSlots")
                    .literal("\"").choices(slots.stream().sorted().toList()).literal("\"");
        }
    }
}
