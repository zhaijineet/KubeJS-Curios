package net.zhaiji.kubejscurios.curios;

import com.google.common.collect.Multimap;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import dev.latvian.mods.rhino.util.RemapForJS;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class CapabilityCurios {
    BiConsumer<SlotContext, ItemStack> curioTick;
    EquipConsumer onEquip;
    EquipConsumer onUnequip;
    BiPredicate<SlotContext, ItemStack> canEquip;
    BiPredicate<SlotContext, ItemStack> canUnequip;
    BiFunction<List<Component>, ItemStack, List<Component>> slotsTooltip;
    final List<Consumer<AttributeModificationContext>> attributeChanges = new ArrayList<>();
    BiConsumer<SlotContext, ItemStack> onEquipFromUse;
    BiFunction<SlotContext, ItemStack, ICurio.SoundInfo> modifyEquipSound;
    BiPredicate<SlotContext, ItemStack> canEquipFromUse;
    DropRuleFunction dropRule;
    Predicate<ItemStack> enabled;
    BiConsumer<SlotContext, ItemStack> curioBreak;
    BiPredicate<SlotContext, ItemStack> canSync;
    BiFunction<SlotContext, ItemStack, CompoundTag> writeSyncData;
    SyncReader readSyncData;
    BiConsumer<SlotContext, ItemStack> afterTick;
    EquipConsumer afterEquip;
    EquipConsumer afterUnequip;
    BiFunction<List<Component>, ItemStack, List<Component>> attributesTooltip;
    FortuneFunction modifyFortuneLevel;
    LootingFunction modifyLootingLevel;
    BiPredicate<SlotContext, ItemStack> makesPiglinsNeutral;
    BiPredicate<SlotContext, ItemStack> canWalkOnPowderedSnow;
    EnderMaskPredicate isEnderMask;

    public static CapabilityCurios create() {
        return new CapabilityCurios();
    }

    @FunctionalInterface
    public interface EquipConsumer {
        void accept(SlotContext slotContext, ItemStack oldStack, ItemStack newStack);
    }

    @FunctionalInterface
    public interface DropRulePredicate {
        boolean test(SlotContext slotContext, DamageSource source, int lootingLevel, boolean recentlyHit, ItemStack stack);
    }

    @FunctionalInterface
    public interface FortuneFunction {
        int apply(SlotContext slotContext, LootContext lootContext, ItemStack stack);
    }

    @FunctionalInterface
    public interface LootingFunction {
        int apply(SlotContext slotContext, DamageSource source, LivingEntity target, int baseLooting, ItemStack stack);
    }

    @FunctionalInterface
    public interface EnderMaskPredicate {
        boolean test(SlotContext slotContext, EnderMan enderMan, ItemStack stack);
    }

    public CapabilityCurios curioTick(BiConsumer<SlotContext, ItemStack> curioTick) {
        this.curioTick = curioTick;
        return this;
    }

    public CapabilityCurios onEquip(EquipConsumer onEquip) {
        this.onEquip = onEquip;
        return this;
    }

    public CapabilityCurios onUnequip(EquipConsumer onUnequip) {
        this.onUnequip = onUnequip;
        return this;
    }

    public CapabilityCurios canEquip(BiPredicate<SlotContext, ItemStack> canEquip) {
        this.canEquip = canEquip;
        return this;
    }

    public CapabilityCurios canUnequip(BiPredicate<SlotContext, ItemStack> canUnequip) {
        this.canUnequip = canUnequip;
        return this;
    }

    public CapabilityCurios modifySlotsTooltip(BiFunction<List<Component>, ItemStack, List<Component>> slotsTooltip) {
        this.slotsTooltip = slotsTooltip;
        return this;
    }

    /**
     * identifier是显示名称，修饰符使用Curios本次回调提供的槽位UUID。
     */
    public CapabilityCurios addAttribute(ResourceLocation attribute, String identifier, double amount, AttributeModifier.Operation operation) {
        attributeChanges.add(context -> context.modifyForSlot(RegistryInfo.ATTRIBUTE.getValue(attribute), identifier, amount, operation));
        return this;
    }

    /**
     * 原样使用指定UUID；同一属性共用固定UUID时不会按槽位叠加。
     */
    @RemapForJS("addAttributeWithUuid")
    public CapabilityCurios addAttribute(ResourceLocation attribute, UUID uuid, double amount, AttributeModifier.Operation operation) {
        if (uuid == null) throw new IllegalArgumentException("addAttributeWithUuid requires a valid UUID");
        attributeChanges.add(context -> context.modifyWithUuid(RegistryInfo.ATTRIBUTE.getValue(attribute), uuid, amount, operation));
        return this;
    }

    public CapabilityCurios modifyAttribute(Consumer<AttributeModificationContext> modifyAttribute) {
        attributeChanges.add(modifyAttribute);
        return this;
    }

    public CapabilityCurios onEquipFromUse(BiConsumer<SlotContext, ItemStack> onEquipFromUse) {
        this.onEquipFromUse = onEquipFromUse;
        return this;
    }

    public CapabilityCurios modifyEquipSound(BiFunction<SlotContext, ItemStack, ICurio.SoundInfo> modifyEquipSound) {
        this.modifyEquipSound = modifyEquipSound;
        return this;
    }

    public CapabilityCurios canEquipFromUse(BiPredicate<SlotContext, ItemStack> canEquipFromUse) {
        this.canEquipFromUse = canEquipFromUse;
        return this;
    }

    public CapabilityCurios canDrop(DropRulePredicate canDrop) {
        this.dropRule = (slotContext, source, lootingLevel, recentlyHit, stack) ->
                canDrop.test(slotContext, source, lootingLevel, recentlyHit, stack) ? ICurio.DropRule.ALWAYS_DROP : ICurio.DropRule.ALWAYS_KEEP;
        return this;
    }

    public CapabilityCurios modifyAttributesTooltip(BiFunction<List<Component>, ItemStack, List<Component>> attributesTooltip) {
        this.attributesTooltip = attributesTooltip;
        return this;
    }

    public CapabilityCurios modifyFortuneLevel(FortuneFunction modifyFortuneLevel) {
        this.modifyFortuneLevel = modifyFortuneLevel;
        return this;
    }

    public CapabilityCurios modifyLootingLevel(LootingFunction modifyLootingLevel) {
        this.modifyLootingLevel = modifyLootingLevel;
        return this;
    }

    public CapabilityCurios makesPiglinsNeutral(BiPredicate<SlotContext, ItemStack> makesPiglinsNeutral) {
        this.makesPiglinsNeutral = makesPiglinsNeutral;
        return this;
    }

    public CapabilityCurios canWalkOnPowderedSnow(BiPredicate<SlotContext, ItemStack> canWalkOnPowderedSnow) {
        this.canWalkOnPowderedSnow = canWalkOnPowderedSnow;
        return this;
    }

    public CapabilityCurios isEnderMask(EnderMaskPredicate isEnderMask) {
        this.isEnderMask = isEnderMask;
        return this;
    }

    @FunctionalInterface
    public interface DropRuleFunction {
        ICurio.DropRule apply(SlotContext slotContext, DamageSource source, int lootingLevel, boolean recentlyHit, ItemStack stack);
    }

    @FunctionalInterface
    public interface SyncReader {
        void accept(SlotContext context, CompoundTag data, ItemStack stack);
    }

    public CapabilityCurios removeAttribute(ResourceLocation attribute) {
        attributeChanges.add(context -> context.modifiers.removeAll(RegistryInfo.ATTRIBUTE.getValue(attribute)));
        return this;
    }

    public CapabilityCurios clearAttributes() {
        attributeChanges.add(context -> context.modifiers.clear());
        return this;
    }

    boolean isEnabled(ItemStack stack) {
        return enabled == null || enabled.test(stack);
    }

    public CapabilityCurios hasCurioCapability(Predicate<ItemStack> enabled) {
        this.enabled = enabled;
        return this;
    }

    public CapabilityCurios dropRule(DropRuleFunction dropRule) {
        this.dropRule = dropRule;
        return this;
    }

    public CapabilityCurios curioBreak(BiConsumer<SlotContext, ItemStack> curioBreak) {
        this.curioBreak = curioBreak;
        return this;
    }

    public CapabilityCurios canSync(BiPredicate<SlotContext, ItemStack> canSync) {
        this.canSync = canSync;
        return this;
    }

    public CapabilityCurios writeSyncData(BiFunction<SlotContext, ItemStack, CompoundTag> writeSyncData) {
        this.writeSyncData = writeSyncData;
        return this;
    }

    public CapabilityCurios readSyncData(SyncReader readSyncData) {
        this.readSyncData = readSyncData;
        return this;
    }

    public CapabilityCurios afterTick(BiConsumer<SlotContext, ItemStack> afterTick) {
        this.afterTick = afterTick;
        return this;
    }

    public CapabilityCurios afterEquip(EquipConsumer afterEquip) {
        this.afterEquip = afterEquip;
        return this;
    }

    public CapabilityCurios afterUnequip(EquipConsumer afterUnequip) {
        this.afterUnequip = afterUnequip;
        return this;
    }

    public CapabilityCurios clearCurioTick() {
        return curioTick((context, stack) -> {});
    }

    public CapabilityCurios clearOnEquip() {
        return onEquip((context, oldStack, newStack) -> {});
    }

    public CapabilityCurios clearOnUnequip() {
        return onUnequip((context, oldStack, newStack) -> {});
    }

    public static class AttributeModificationContext {
        public final SlotContext slotContext;
        public final UUID uuid;
        public final ItemStack stack;
        public final Multimap<Attribute, AttributeModifier> modifiers;

        public AttributeModificationContext(SlotContext slotContext, UUID uuid, ItemStack stack, Multimap<Attribute, AttributeModifier> modifiers) {
            this.slotContext = slotContext;
            this.uuid = uuid;
            this.stack = stack;
            this.modifiers = modifiers;
        }

        /**
         * @deprecated 使用modifyForSlot沿用槽位UUID。
         */
        @Deprecated
        public AttributeModificationContext modify(Attribute attribute, String identifier, double amount, AttributeModifier.Operation operation) {
            return modifyForSlot(attribute, identifier, amount, operation);
        }

        public AttributeModificationContext modifyForSlot(Attribute attribute, String identifier, double amount, AttributeModifier.Operation operation) {
            return put(attribute, uuid, identifier, amount, operation);
        }

        public AttributeModificationContext modifyWithUuid(Attribute attribute, UUID modifierUuid, double amount, AttributeModifier.Operation operation) {
            return put(attribute, modifierUuid, modifierUuid.toString(), amount, operation);
        }

        /**
         * @deprecated 使用modifyWithUuid指定UUID或modifyForSlot沿用槽位UUID。
         */
        @Deprecated
        public AttributeModificationContext modify(Attribute attribute, UUID modifierUuid, String identifier, double amount, AttributeModifier.Operation operation) {
            return put(attribute, modifierUuid, identifier, amount, operation);
        }

        private AttributeModificationContext put(Attribute attribute, UUID modifierUuid, String identifier, double amount, AttributeModifier.Operation operation) {
            removeByUuid(attribute, modifierUuid);
            modifiers.put(attribute, new AttributeModifier(modifierUuid, identifier, amount, operation));
            return this;
        }

        public AttributeModificationContext removeByUuid(Attribute attribute, UUID modifierUuid) {
            modifiers.get(attribute).removeIf(modifier -> modifier.getId().equals(modifierUuid));
            return this;
        }

        public AttributeModificationContext remove(Attribute attribute, String identifier) {
            this.modifiers.get(attribute).removeIf(modifier -> modifier.getName().equals(identifier));
            return this;
        }
    }

    /**
     * @deprecated 使用CurioCapability.create()创建配置。
     */
    @Deprecated
    public static class CuriosCapabilityBuilder {
        public static final CuriosCapabilityBuilder INSTANCE = new CuriosCapabilityBuilder();

        @Deprecated
        public CapabilityCurios create() {
            return CapabilityCurios.create();
        }
    }
}
