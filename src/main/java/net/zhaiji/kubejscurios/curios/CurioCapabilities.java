package net.zhaiji.kubejscurios.curios;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class CurioCapabilities {
    public enum Mode {
        SET, WRAP, LEGACY
    }

    public record Layer(CapabilityCurios capability, Mode mode) {
    }

    private record Registration(Supplier<Item> item, Layer layer) {
    }

    private static final List<Registration> PENDING = new ArrayList<>();
    private static volatile Map<Item, List<Layer>> definitions = Map.of();

    private CurioCapabilities() {
    }

    public static void register(Supplier<Item> item, CapabilityCurios capability, Mode mode) {
        Objects.requireNonNull(capability, "Expected CurioCapability.create()");
        PENDING.add(new Registration(item, new Layer(capability, mode)));
    }

    // ItemBuilder在注册完成前不可解引用。按脚本声明顺序合并新建和修改事件。
    public static void load() {
        if (PENDING.isEmpty()) return;
        Map<Item, List<Layer>> resolved = new IdentityHashMap<>();
        for (Registration registration : PENDING) {
            List<Layer> layers = resolved.computeIfAbsent(registration.item().get(), item -> new ArrayList<>());
            Layer layer = registration.layer();
            if (layer.mode() != Mode.WRAP) layers.clear();
            layers.add(layer);
        }
        resolved.replaceAll((item, layers) -> List.copyOf(layers));
        definitions = resolved;
        PENDING.clear();
    }

    public static List<Layer> get(ItemStack stack) {
        return stack.isEmpty() ? null : definitions.get(stack.getItem());
    }

    public static ICurio apply(ItemStack stack, ICurio original, List<Layer> layers) {
        ICurio result = original;
        for (Layer layer : layers) {
            if (!layer.capability().isEnabled(stack)) return null;
            result = new ScriptCurio(stack, result, layer);
        }
        return result;
    }
}
