package net.zhaiji.kubejscurios.kubejs;

import moe.wolfgirl.probejs.plugin.ProbeJSPlugin;
import moe.wolfgirl.probejs.snippet.SnippetRegisterer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import top.theillusivec4.curios.api.CuriosApi;

public final class CuriosProbeJSPlugin extends ProbeJSPlugin {
    @Override
    public void addSnippets(SnippetRegisterer snippets) {
        boolean useClientSlots = ServerLifecycleHooks.getCurrentServer() == null;
        var slots = CuriosApi.getSlots(useClientSlots).keySet();
        if (!slots.isEmpty()) {
            snippets.snippet("kubejs_curios:slots").prefix("@CurioSlots")
                    .literal("\"").choices(slots.stream().sorted().toList()).literal("\"");
        }
    }
}
