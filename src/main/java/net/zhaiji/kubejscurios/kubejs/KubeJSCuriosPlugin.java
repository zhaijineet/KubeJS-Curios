package net.zhaiji.kubejscurios.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.TypeWrapperRegistry;
import dev.latvian.mods.rhino.BaseFunction;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.fml.loading.FMLEnvironment;
import net.zhaiji.kubejscurios.curios.CapabilityCurios;
import net.zhaiji.kubejscurios.curios.ScriptRenderers;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.function.Consumer;

public class KubeJSCuriosPlugin implements KubeJSPlugin {
    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(KubeJSCuriosEvents.GROUP);
    }

    @Override
    public void afterInit() {
        if (FMLEnvironment.dist.isClient()) {
            ScriptRenderers.reload();
        }
    }

    // 兼容早期2.0脚本中的回调写法，公开方法只暴露具体类型。
    @Override
    @SuppressWarnings("unchecked")
    public void registerTypeWrappers(TypeWrapperRegistry registry) {
        registry.register(CapabilityCurios.class, (value, type) -> value instanceof BaseFunction, (context, value, type) -> {
            var configure = (Consumer<CapabilityCurios>) context.createInterfaceAdapter(TypeInfo.of(Consumer.class), (BaseFunction) value);
            CapabilityCurios capability = CapabilityCurios.create();
            configure.accept(capability);
            return capability;
        });
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("CurioCapability", CapabilityCurios.class);
        bindings.add("CuriosJSCapabilityBuilder", CapabilityCurios.CuriosCapabilityBuilder.INSTANCE);
        bindings.add("CuriosApi", CuriosApi.class);
        if (FMLEnvironment.dist.isClient()) {
            bindings.add("CuriosRenderer", ICurioRenderer.class);
            bindings.add("ModelResourceLocation", ModelResourceLocation.class);
            bindings.add("OverlayTexture", OverlayTexture.class);
        }
    }
}
