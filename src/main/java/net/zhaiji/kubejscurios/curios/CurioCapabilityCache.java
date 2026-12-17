package net.zhaiji.kubejscurios.curios;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullConsumer;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.List;

public final class CurioCapabilityCache {
    private LazyOptional<ICurio> source = LazyOptional.empty();
    private LazyOptional<ICurio> current = LazyOptional.empty();
    private List<CurioCapabilities.Layer> definitions;
    private final NonNullConsumer<LazyOptional<ICurio>> listener = ignored -> clear();

    public LazyOptional<ICurio> get(ItemStack stack, LazyOptional<ICurio> original, List<CurioCapabilities.Layer> layers) {
        for (CurioCapabilities.Layer layer : layers) {
            if (!layer.capability().isEnabled(stack)) {
                invalidate();
                return LazyOptional.empty();
            }
        }
        if (source != original || definitions != layers || !current.isPresent()) {
            invalidate();
            source = original;
            definitions = layers;
            current = LazyOptional.of(() -> CurioCapabilities.wrap(stack, original.orElse(null), layers));
            if (source.isPresent()) source.addListener(listener);
        }
        return current;
    }

    public void invalidate() {
        if (source.isPresent()) source.removeListener(listener);
        clear();
    }

    private void clear() {
        LazyOptional<ICurio> previous = current;
        current = LazyOptional.empty();
        source = LazyOptional.empty();
        definitions = null;
        previous.invalidate();
    }
}
