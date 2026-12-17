package net.zhaiji.kubejscurios.curios;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.fml.util.thread.EffectiveSide;
import org.jspecify.annotations.Nullable;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.List;

final class ScriptCurio implements ICurio {
    private final ItemStack stack;
    @Nullable private final ICurio original;
    private final CapabilityCurios builder;
    private final boolean legacy;

    ScriptCurio(ItemStack stack, @Nullable ICurio original, CurioCapabilities.Layer layer) {
        this.stack = stack;
        this.original = layer.mode() == CurioCapabilities.Mode.WRAP ? original : null;
        this.builder = layer.capability();
        this.legacy = layer.mode() == CurioCapabilities.Mode.LEGACY;
    }

    @Override
    public ItemStack getStack() {
        return stack;
    }

    @Override
    public void curioTick(SlotContext slotContext) {
        if (builder.curioTick != null) {
            builder.curioTick.accept(slotContext, stack);
        } else if (original != null) {
            original.curioTick(slotContext);
        } else {
            ICurio.super.curioTick(slotContext);
        }
        if (builder.afterTick != null) builder.afterTick.accept(slotContext, stack);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack) {
        if (builder.onEquip != null) {
            builder.onEquip.accept(slotContext, prevStack, stack);
        } else if (original != null) {
            original.onEquip(slotContext, prevStack);
        } else {
            ICurio.super.onEquip(slotContext, prevStack);
        }
        if (builder.afterEquip != null) builder.afterEquip.accept(slotContext, prevStack, stack);
    }

    @Override
    public void onStateChange(SlotContext slotContext, ItemStack prevStack) {
        if (builder.onStateChange != null) {
            builder.onStateChange.accept(slotContext, prevStack, stack);
        } else if (original != null) {
            original.onStateChange(slotContext, prevStack);
        } else {
            ICurio.super.onStateChange(slotContext, prevStack);
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack) {
        if (builder.onUnequip != null) {
            builder.onUnequip.accept(slotContext, stack, newStack);
        } else if (original != null) {
            original.onUnequip(slotContext, newStack);
        } else {
            ICurio.super.onUnequip(slotContext, newStack);
        }
        if (builder.afterUnequip != null) builder.afterUnequip.accept(slotContext, stack, newStack);
    }

    @Override
    public boolean canEquip(SlotContext slotContext) {
        if (builder.canEquip != null) return builder.canEquip.test(slotContext, stack);
        return original == null ? ICurio.super.canEquip(slotContext) : original.canEquip(slotContext);
    }

    @Override
    public boolean canUnequip(SlotContext slotContext) {
        if (builder.canUnequip != null) return builder.canUnequip.test(slotContext, stack);
        return original == null ? ICurio.super.canUnequip(slotContext) : original.canUnequip(slotContext);
    }

    @Override
    public List<Component> getSlotsTooltip(List<Component> tooltips, Item.TooltipContext context) {
        if (builder.slotsTooltip != null) return builder.slotsTooltip.apply(tooltips, context, stack);
        return original == null ? ICurio.super.getSlotsTooltip(tooltips, context) : original.getSlotsTooltip(tooltips, context);
    }

    private record Modifier(Holder<Attribute> attribute, AttributeModifier value) {}

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers() {
        CurioAttributeModifiers defaults = original == null
                ? CurioAttributeModifiers.EMPTY
                : original.getDefaultCurioAttributeModifiers();
        if (builder.attributeChanges.isEmpty()) return defaults;
        var slots = CuriosSlotTypes.getItemSlotTypes(stack, EffectiveSide.get().isClient());
        if (slots.isEmpty()) return defaults;
        // 相同加成只保留一个基础ID，槽位和下标由Curios在应用时追加。
        var grouped = LinkedHashMultimap.<Modifier, String>create();
        for (var slot : slots.entrySet()) {
            if (slot.getValue() == null) continue;
            Multimap<Holder<Attribute>, AttributeModifier> base = LinkedHashMultimap.create();
            for (CurioAttributeModifiers.Entry entry : defaults.modifiers()) {
                if (entry.slotType().matches(slot.getValue())) {
                    base.put(entry.attributeHolder(), entry.modifier());
                }
            }
            var context = new CapabilityCurios.AttributeModificationContext(
                    new SlotContext(slot.getKey(), null, -1, false, true),
                    CuriosResources.resource(slot.getKey()),
                    stack,
                    base
            );
            applyAttributeChanges(context);
            base.forEach((attribute, modifier) -> grouped.put(new Modifier(attribute, modifier), slot.getKey()));
        }
        CurioAttributeModifiers.Builder result = CurioAttributeModifiers.builder();
        grouped.asMap().forEach((modifier, types) -> result.addModifier(
                modifier.attribute(), modifier.value(), ScriptSlotPredicate.of(types.toArray(String[]::new))));
        return result.build().withTooltip(defaults.showInTooltip());
    }

    private void applyAttributeChanges(CapabilityCurios.AttributeModificationContext context) {
        for (var change : builder.attributeChanges) change.accept(context);
    }

    @Deprecated
    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, Identifier identifier) {
        Multimap<Holder<Attribute>, AttributeModifier> base = LinkedHashMultimap.create();
        if (original != null) {
            base.putAll(original.getAttributeModifiers(slotContext, identifier));
        }
        if (builder.attributeChanges.isEmpty()) return base;
        var context = new CapabilityCurios.AttributeModificationContext(slotContext, identifier, stack, base);
        applyAttributeChanges(context);
        return context.getModifiers();
    }

    @Override
    public void onEquipFromUse(SlotContext slotContext) {
        if (builder.onEquipFromUse != null) {
            builder.onEquipFromUse.accept(slotContext, stack);
        } else if (original != null) {
            original.onEquipFromUse(slotContext);
        } else {
            ICurio.super.onEquipFromUse(slotContext);
        }
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext) {
        if (builder.modifyEquipSound != null) return builder.modifyEquipSound.apply(slotContext, stack);
        return original == null ? ICurio.super.getEquipSound(slotContext) : original.getEquipSound(slotContext);
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext) {
        if (builder.canEquipFromUse != null) return builder.canEquipFromUse.test(slotContext, stack);
        if (legacy) return true;
        return original == null ? ICurio.super.canEquipFromUse(slotContext) : original.canEquipFromUse(slotContext);
    }

    @Override
    public DropRule getDropRule(SlotContext slotContext, DamageSource source, boolean recentlyHit) {
        if (builder.dropRule != null) return builder.dropRule.apply(slotContext, source, recentlyHit, stack);
        return original == null ? ICurio.super.getDropRule(slotContext, source, recentlyHit) : original.getDropRule(slotContext, source, recentlyHit);
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltips, Item.TooltipContext context) {
        if (builder.attributesTooltip != null) return builder.attributesTooltip.apply(tooltips, context, stack);
        return original == null ? ICurio.super.getAttributesTooltip(tooltips, context) : original.getAttributesTooltip(tooltips, context);
    }

    @Override
    public int getFortuneLevel(SlotContext slotContext, LootContext lootContext) {
        if (builder.modifyFortuneLevel != null) return builder.modifyFortuneLevel.apply(slotContext, lootContext, stack);
        return original == null ? ICurio.super.getFortuneLevel(slotContext, lootContext) : original.getFortuneLevel(slotContext, lootContext);
    }

    @Override
    public int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext) {
        if (builder.modifyLootingLevel != null) return builder.modifyLootingLevel.apply(slotContext, lootContext, stack);
        return original == null ? ICurio.super.getLootingLevel(slotContext, lootContext) : original.getLootingLevel(slotContext, lootContext);
    }

    @Override
    public boolean makesPiglinsNeutral(SlotContext slotContext) {
        if (builder.makesPiglinsNeutral != null) return builder.makesPiglinsNeutral.test(slotContext, stack);
        return original == null ? ICurio.super.makesPiglinsNeutral(slotContext) : original.makesPiglinsNeutral(slotContext);
    }

    @Override
    public boolean canWalkOnPowderedSnow(SlotContext slotContext) {
        if (builder.canWalkOnPowderedSnow != null) return builder.canWalkOnPowderedSnow.test(slotContext, stack);
        return original == null ? ICurio.super.canWalkOnPowderedSnow(slotContext) : original.canWalkOnPowderedSnow(slotContext);
    }

    @Override
    public boolean isEnderMask(SlotContext slotContext, EnderMan enderMan) {
        if (builder.isEnderMask != null) return builder.isEnderMask.test(slotContext, enderMan, stack);
        return original == null ? ICurio.super.isEnderMask(slotContext, enderMan) : original.isEnderMask(slotContext, enderMan);
    }

    @Override
    public void curioBreak(SlotContext slotContext) {
        if (builder.curioBreak != null) {
            builder.curioBreak.accept(slotContext, stack);
        } else if (original != null) {
            original.curioBreak(slotContext);
        } else {
            ICurio.super.curioBreak(slotContext);
        }
    }

    @Override
    public boolean canSync(SlotContext slotContext) {
        if (builder.canSync != null) return builder.canSync.test(slotContext, stack);
        return original == null ? ICurio.super.canSync(slotContext) : original.canSync(slotContext);
    }

    @Override
    public CompoundTag writeSyncData(SlotContext slotContext) {
        if (builder.writeSyncData != null) return builder.writeSyncData.apply(slotContext, stack);
        return original == null ? ICurio.super.writeSyncData(slotContext) : original.writeSyncData(slotContext);
    }

    @Override
    public void readSyncData(SlotContext slotContext, CompoundTag data) {
        if (builder.readSyncData != null) {
            builder.readSyncData.accept(slotContext, data, stack);
        } else if (original != null) {
            original.readSyncData(slotContext, data);
        } else {
            ICurio.super.readSyncData(slotContext, data);
        }
    }
}
