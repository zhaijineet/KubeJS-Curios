package net.zhaiji.kubejscurios.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.rhino.BaseFunction;
import dev.latvian.mods.rhino.NativeJavaObject;
import dev.latvian.mods.rhino.util.wrap.TypeWrappers;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.zhaiji.kubejscurios.curios.CapabilityCurios;
import net.zhaiji.kubejscurios.curios.ScriptRenderers;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.function.Consumer;

public class KubeJSCuriosPlugin extends KubeJSPlugin {
    @Override
    public void registerEvents() {
        KubeJSCuriosEvents.GROUP.register();
    }

    @Override
    public void afterInit() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ScriptRenderers.reload());
    }

    // 兼容早期2.0脚本中的回调写法，公开方法只暴露具体类型。
    @Override
    @SuppressWarnings("unchecked")
    public void registerTypeWrappers(ScriptType type, TypeWrappers wrappers) {
        wrappers.register(CapabilityCurios.class, BaseFunction.class::isInstance, (context, value) -> {
            var configure = (Consumer<CapabilityCurios>) NativeJavaObject.createInterfaceAdapter(context, Consumer.class, (BaseFunction) value);
            CapabilityCurios capability = CapabilityCurios.create();
            configure.accept(capability);
            return capability;
        });
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("CurioCapability", CapabilityCurios.class);
        event.add("CuriosJSCapabilityBuilder", CapabilityCurios.CuriosCapabilityBuilder.INSTANCE);
        event.add("CuriosApi", CuriosApi.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            event.add("CuriosRenderer", ICurioRenderer.class);
            event.add("ModelResourceLocation", ModelResourceLocation.class);
            event.add("OverlayTexture", OverlayTexture.class);
        });
    }
}
