package net.zhaiji.kubejscurios.curios;

import com.google.common.collect.Multimap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public interface KubeJSCuriosHelper {
    default CuriosAccess curios() {
        return new CuriosAccess((LivingEntity) this);
    }

    @Deprecated
    default Optional<ISlotType> getCuriosRegistrySlot(String slot) {
        return curios().findRegisteredSlotType(slot);
    }

    @Deprecated
    default Map<String, ISlotType> getCuriosRegistrySlots() {
        return curios().getRegisteredSlotTypes();
    }

    @Deprecated
    default Map<String, ISlotType> getEntityCuriosRegistrySlots() {
        return curios().getEntitySlotTypes();
    }

    @Deprecated
    default LazyOptional<ICurio> getCurioCapability(ItemStack stack) {
        return curios().findCapability(stack);
    }

    @Deprecated
    default Optional<ICuriosItemHandler> findCuriosInventory() {
        return curios().findInventory();
    }

    @Deprecated
    default boolean hasCuriosInventory() {
        return curios().hasInventory();
    }

    @Deprecated
    default ICuriosItemHandler getCuriosInventory() {
        return curios().requireInventory();
    }

    @Deprecated
    default Map<String, ICurioStacksHandler> getAllCurios() {
        return curios().getSlotHandlers();
    }

    @Deprecated
    default Map<String, ISlotType> getStackInCuriosSlots(ItemStack stack) {
        return curios().getSlotTypesForStack(stack);
    }

    @Deprecated
    default Optional<ICurioStacksHandler> getCuriosStacksHandler(String slot) {
        return curios().findSlotHandler(slot);
    }

    @Deprecated
    default int getCuriosSlotCount() {
        return curios().getTotalSlotCount();
    }

    @Deprecated
    default int getVisibleCuriosSlotCount() {
        return curios().getVisibleSlotCount();
    }

    @Deprecated
    default int getCuriosSlotCount(String slot) {
        return curios().getSlotCount(slot);
    }

    @Deprecated
    default Optional<IItemHandlerModifiable> findEquippedCurios() {
        return curios().findEquipmentHandler();
    }

    @Deprecated
    default IItemHandlerModifiable getEquippedCurios() {
        return curios().requireEquipmentHandler();
    }

    @Deprecated
    default void setEquippedCurio(String slot, int index, ItemStack stack) {
        curios().setEquippedStack(slot, index, stack);
    }

    @Deprecated
    default boolean isCuriosEquipped(Item item) {
        return curios().isEquippedItem(item);
    }

    @Deprecated
    default boolean isCuriosEquipped(Predicate<ItemStack> filter) {
        return curios().isEquippedWhere(filter);
    }

    @Deprecated
    default Optional<SlotResult> findFirstCurio(Item item) {
        return curios().findFirstByItem(item);
    }

    @Deprecated
    default Optional<SlotResult> findFirstCurio(Predicate<ItemStack> filter) {
        return curios().findFirstWhere(filter);
    }

    @Deprecated
    default List<SlotResult> findCurios(Item item) {
        return curios().findByItem(item);
    }

    @Deprecated
    default List<SlotResult> findCurios(Predicate<ItemStack> filter) {
        return curios().findWhere(filter);
    }

    @Deprecated
    default List<SlotResult> findCurios(String... slots) {
        return curios().findInSlots(slots);
    }

    @Deprecated
    default Optional<SlotResult> findCurio(String slot, int index) {
        return curios().findAt(slot, index);
    }

    @Deprecated
    default ItemStack getCuriosStack(String slot, int index) {
        return curios().getEquippedStack(slot, index);
    }

    @Deprecated
    default void addCuriosSlotModifier(String slot, UUID uuid, String identifier, double amount, AttributeModifier.Operation operation) {
        curios().addPermanentSlotModifier(slot, uuid, identifier, amount, operation);
    }

    @Deprecated
    default void addCuriosSlotModifier(String slot, String identifier, double amount, AttributeModifier.Operation operation) {
        curios().addPermanentSlotModifier(slot, legacySlotModifierUuid(identifier), identifier, amount, operation);
    }

    @Deprecated
    default void addTransientCuriosSlotModifier(String slot, UUID uuid, String identifier, double amount, AttributeModifier.Operation operation) {
        curios().addTransientSlotModifier(slot, uuid, identifier, amount, operation);
    }

    @Deprecated
    default void addTransientCuriosSlotModifier(String slot, String identifier, double amount, AttributeModifier.Operation operation) {
        curios().addTransientSlotModifier(slot, legacySlotModifierUuid(identifier), identifier, amount, operation);
    }

    @Deprecated
    default void addCuriosSlotModifiers(Multimap<String, AttributeModifier> modifiers) {
        curios().addPermanentSlotModifiers(modifiers);
    }

    @Deprecated
    default void addTransientCuriosSlotModifiers(Multimap<String, AttributeModifier> modifiers) {
        curios().addTransientSlotModifiers(modifiers);
    }

    @Deprecated
    default void removeCuriosSlotModifier(String slot, UUID uuid) {
        curios().removeSlotModifier(slot, uuid);
    }

    @Deprecated
    default void removeCuriosSlotModifier(String slot, String identifier) {
        curios().removeSlotModifier(slot, legacySlotModifierUuid(identifier));
    }

    @Deprecated
    default void removeCuriosSlotModifiers(Multimap<String, AttributeModifier> modifiers) {
        curios().removeSlotModifiers(modifiers);
    }

    @Deprecated
    default void clearCuriosSlotModifiers() {
        curios().clearSlotModifiers();
    }

    @Deprecated
    default Multimap<String, AttributeModifier> getCuriosSlotModifiers() {
        return curios().getAllSlotModifiers();
    }

    @Deprecated
    default Map<UUID, AttributeModifier> getCuriosSlotModifiers(String slot) {
        return curios().getSlotModifiers(slot);
    }

    @Deprecated
    default Set<AttributeModifier> getCuriosPermanentSlotModifiers(String slot) {
        return curios().getPermanentSlotModifiers(slot);
    }

    @Deprecated
    default Collection<AttributeModifier> getCuriosSlotModifiers(String slot, AttributeModifier.Operation operation) {
        return curios().getSlotModifiersByOperation(slot, operation);
    }

    // 仅旧脚本按名称增删时沿用1.x存档中的永久修饰符ID。
    private static UUID legacySlotModifierUuid(String identifier) {
        int hash = identifier.hashCode();
        return new UUID(hash, hash);
    }
}
