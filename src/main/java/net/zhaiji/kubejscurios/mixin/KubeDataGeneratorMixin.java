package net.zhaiji.kubejscurios.mixin;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.generator.KubeResourceGenerator;
import net.minecraft.resources.ResourceLocation;
import net.zhaiji.kubejscurios.kubejs.CurioDataValidator;
import net.zhaiji.kubejscurios.kubejs.CurioEntityBuilder;
import net.zhaiji.kubejscurios.kubejs.CurioSlotBuilder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = KubeDataGenerator.class, remap = false)
public interface KubeDataGeneratorMixin extends KubeResourceGenerator {
    default CurioSlotBuilder addCurioSlot(String slot) {
        JsonObject data = new JsonObject();
        addCurioSlot(slot, data);
        return new CurioSlotBuilder(data);
    }

    default void addCurioSlot(String slot, JsonObject options) {
        JsonObject data = CurioDataValidator.validateSlot(slot, options);
        json(ResourceLocation.fromNamespaceAndPath("kubejs", "curios/slots/" + slot), data);
    }

    default CurioEntityBuilder addCurioEntity(String fileName) {
        JsonObject data = new JsonObject();
        addCurioEntity(fileName, data);
        return new CurioEntityBuilder(data);
    }

    default void addCurioEntity(String fileName, JsonObject options) {
        JsonObject data = CurioDataValidator.validateEntity(fileName, options);
        json(ResourceLocation.fromNamespaceAndPath("kubejs", "curios/entities/" + fileName), data);
    }
}
