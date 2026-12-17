package net.zhaiji.kubejscurios.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.script.data.DataPackEventJS;
import net.minecraft.resources.ResourceLocation;
import net.zhaiji.kubejscurios.kubejs.CurioDataValidator;
import net.zhaiji.kubejscurios.kubejs.CurioEntityBuilder;
import net.zhaiji.kubejscurios.kubejs.CurioSlotBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(value = DataPackEventJS.class, remap = false)
public abstract class DataPackEventJSMixin {
    @Unique
    private final Map<ResourceLocation, JsonObject> kubejs_curios$definitions = new LinkedHashMap<>();

    @Shadow
    public abstract void addJson(ResourceLocation location, JsonElement data);

    public CurioSlotBuilder addCurioSlot(String slot) {
        JsonObject data = new JsonObject();
        addCurioSlot(slot, data);
        return new CurioSlotBuilder(data);
    }

    public void addCurioSlot(String slot, JsonObject options) {
        JsonObject data = CurioDataValidator.validateSlot(slot, options);
        kubejs_curios$definitions.put(ResourceLocation.fromNamespaceAndPath("kubejs", "curios/slots/" + slot), data);
    }

    public CurioEntityBuilder addCurioEntity(String fileName) {
        JsonObject data = new JsonObject();
        addCurioEntity(fileName, data);
        return new CurioEntityBuilder(data);
    }

    public void addCurioEntity(String fileName, JsonObject options) {
        JsonObject data = CurioDataValidator.validateEntity(fileName, options);
        kubejs_curios$definitions.put(ResourceLocation.fromNamespaceAndPath("kubejs", "curios/entities/" + fileName), data);
    }

    // 1.20.1的addJson立即序列化，等脚本完成链式配置再挂载数据包。
    @Inject(method = "afterPosted", at = @At("HEAD"))
    private void kubejs_curios$writeDefinitions(EventResult result, CallbackInfo callback) {
        kubejs_curios$definitions.forEach(this::addJson);
        kubejs_curios$definitions.clear();
    }
}
