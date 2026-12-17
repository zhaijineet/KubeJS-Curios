package net.zhaiji.kubejscurios.kubejs;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.EntityType;

import java.util.Objects;

public final class CurioEntityBuilder {
    private final JsonObject data;

    public CurioEntityBuilder(JsonObject data) {
        this.data = data;
    }

    public CurioEntityBuilder entities(EntityType<?>... entityTypes) {
        for (EntityType<?> entityType : Objects.requireNonNull(entityTypes, "entities")) {
            var identifier = EntityType.getKey(Objects.requireNonNull(entityType, "entityType"));
            CurioDataValidator.appendUnique(data, "entities", identifier.toString());
        }
        return this;
    }

    public CurioEntityBuilder player() {
        return entities(EntityType.PLAYER);
    }

    public CurioEntityBuilder slots(String... slots) {
        for (String slot : Objects.requireNonNull(slots, "slots")) {
            CurioDataValidator.checkName("槽位", slot);
            CurioDataValidator.appendUnique(data, "slots", slot);
        }
        return this;
    }

    public CurioEntityBuilder replace(boolean replace) {
        data.addProperty("replace", replace);
        return this;
    }
}
