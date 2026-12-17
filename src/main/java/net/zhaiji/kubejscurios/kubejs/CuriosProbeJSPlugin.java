package net.zhaiji.kubejscurios.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import net.minecraftforge.server.ServerLifecycleHooks;
import top.theillusivec4.curios.api.CuriosApi;
import zzzank.probejs.lang.snippet.SnippetDump;
import zzzank.probejs.plugin.ProbeJSPlugin;
import zzzank.probejs.plugin.ProbeJSPlugins;

public final class CuriosProbeJSPlugin extends KubeJSPlugin implements ProbeJSPlugin {
    @Override
    public void init() {
        ProbeJSPlugins.register(this);
    }

    @Override
    public void addVSCodeSnippets(SnippetDump snippets) {
        boolean useClientSlots = ServerLifecycleHooks.getCurrentServer() == null;
        var slots = CuriosApi.getSlots(useClientSlots).keySet();
        if (!slots.isEmpty()) {
            snippets.snippet("kubejs_curios:slots").prefix("@CurioSlots")
                    .literal("\"").choices(slots.stream().sorted().toList()).literal("\"");
        }
    }
}
