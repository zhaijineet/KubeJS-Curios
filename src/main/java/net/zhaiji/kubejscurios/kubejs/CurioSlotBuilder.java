package net.zhaiji.kubejscurios.kubejs;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.Objects;

public final class CurioSlotBuilder {
    public enum Operation {
        SET, ADD, REMOVE
    }

    private final JsonObject data;

    public CurioSlotBuilder(JsonObject data) {
        this.data = data;
    }

    /** 默认按SET合并，缩减已有槽位时可配合replace(true)。 */
    public CurioSlotBuilder size(int size) {
        CurioDataValidator.checkSize(size);
        data.addProperty("size", size);
        return this;
    }

    public CurioSlotBuilder operation(Operation operation) {
        data.addProperty("operation", Objects.requireNonNull(operation, "operation").name());
        return this;
    }

    public CurioSlotBuilder replace(boolean replace) {
        data.addProperty("replace", replace);
        return this;
    }

    public CurioSlotBuilder order(int order) {
        data.addProperty("order", order);
        return this;
    }

    public CurioSlotBuilder icon(ResourceLocation icon) {
        data.addProperty("icon", Objects.requireNonNull(icon, "icon").toString());
        return this;
    }

    public CurioSlotBuilder validators(ResourceLocation... validators) {
        for (ResourceLocation validator : Objects.requireNonNull(validators, "validators")) {
            CurioDataValidator.appendUnique(data, "validators", Objects.requireNonNull(validator, "validator").toString());
        }
        return this;
    }

    public CurioSlotBuilder dropRule(ICurio.DropRule dropRule) {
        data.addProperty("drop_rule", Objects.requireNonNull(dropRule, "dropRule").name());
        return this;
    }

    public CurioSlotBuilder renderToggle(boolean renderToggle) {
        data.addProperty("render_toggle", renderToggle);
        return this;
    }

    public CurioSlotBuilder addCosmetic(boolean addCosmetic) {
        data.addProperty("add_cosmetic", addCosmetic);
        return this;
    }

    public CurioSlotBuilder useNativeGui(boolean useNativeGui) {
        data.addProperty("use_native_gui", useNativeGui);
        return this;
    }
}
