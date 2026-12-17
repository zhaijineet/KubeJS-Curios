package net.zhaiji.kubejscurios.curios;

import dev.latvian.mods.kubejs.item.ItemModificationKubeEvent;
import net.minecraft.core.HolderLookup;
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

    private static final List<Registration> STARTUP = new ArrayList<>();
    private static final List<Registration> MODIFICATIONS = new ArrayList<>();
    private static HolderLookup.Provider pendingRegistries;
    private static volatile Map<Item, List<Layer>> definitions = Map.of();

    private CurioCapabilities() {
    }

    public static void register(Supplier<Item> item, CapabilityCurios capability, Mode mode) {
        Objects.requireNonNull(capability, "Expected CurioCapability.create()");
        STARTUP.add(new Registration(item, new Layer(capability, mode)));
    }

    // 组件初始化会在数据包重载时重新执行。新一轮构建不能沿用上次未成功绑定的回调。
    public static void modify(ItemModificationKubeEvent.ItemModifications item, CapabilityCurios capability, Mode mode) {
        Objects.requireNonNull(capability, "Expected CurioCapability.create()");
        if (pendingRegistries != item.registries()) {
            MODIFICATIONS.clear();
            pendingRegistries = item.registries();
        }
        Item target = item.item();
        MODIFICATIONS.add(new Registration(() -> target, new Layer(capability, mode)));
    }

    // 此时ItemBuilder已可解引用，且所有延后执行的ItemEvents.modification都已完成。
    public static void bind(boolean updateStaticData) {
        if (updateStaticData) {
            Map<Item, List<Layer>> resolved = new IdentityHashMap<>();
            STARTUP.forEach(registration -> applyRegistration(resolved, registration));
            MODIFICATIONS.forEach(registration -> applyRegistration(resolved, registration));
            resolved.replaceAll((item, layers) -> List.copyOf(layers));
            definitions = resolved;
        }
        MODIFICATIONS.clear();
        pendingRegistries = null;
    }

    private static void applyRegistration(Map<Item, List<Layer>> resolved, Registration registration) {
        List<Layer> layers = resolved.computeIfAbsent(registration.item().get(), item -> new ArrayList<>());
        Layer layer = registration.layer();
        if (layer.mode() != Mode.WRAP) layers.clear();
        layers.add(layer);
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
