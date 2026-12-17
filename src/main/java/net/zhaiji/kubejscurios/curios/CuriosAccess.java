package net.zhaiji.kubejscurios.curios;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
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
import java.util.function.Predicate;

/**
 * 供entity.curios()使用，每次操作都重新查询实体的Curios背包。
 */
public final class CuriosAccess {
    private final LivingEntity entity;

    CuriosAccess(LivingEntity entity) {
        this.entity = entity;
    }

    public Optional<ISlotType> findRegisteredSlotType(String slot) {
        return CuriosApi.getSlot(slot, entity.level());
    }

    public Map<String, ISlotType> getRegisteredSlotTypes() {
        return CuriosApi.getSlots(entity.level());
    }

    public Map<String, ISlotType> getEntitySlotTypes() {
        return CuriosApi.getEntitySlots(entity);
    }

    public Map<String, ISlotType> getSlotTypesForStack(ItemStack stack) {
        return CuriosApi.getItemStackSlots(stack, entity.level());
    }

    public Optional<ICurio> findCapability(ItemStack stack) {
        return CuriosApi.getCurio(stack);
    }

    public Optional<ICuriosItemHandler> findInventory() {
        return CuriosApi.getCuriosInventory(entity);
    }

    public boolean hasInventory() {
        return findInventory().isPresent();
    }

    public ICuriosItemHandler requireInventory() {
        return findInventory().orElseThrow(() -> new IllegalStateException("Entity has no Curios inventory: " + entity));
    }

    public Map<String, ICurioStacksHandler> getSlotHandlers() {
        return findInventory().map(ICuriosItemHandler::getCurios).orElse(Map.of());
    }

    public Optional<ICurioStacksHandler> findSlotHandler(String slot) {
        return findInventory().flatMap(handler -> handler.getStacksHandler(slot));
    }

    public int getTotalSlotCount() {
        return findInventory().map(ICuriosItemHandler::getSlots).orElse(0);
    }

    public int getVisibleSlotCount() {
        return findInventory().map(ICuriosItemHandler::getVisibleSlots).orElse(0);
    }

    public int getSlotCount(String slot) {
        return findSlotHandler(slot).map(ICurioStacksHandler::getSlots).orElse(0);
    }

    public Optional<IItemHandlerModifiable> findEquipmentHandler() {
        return findInventory().map(ICuriosItemHandler::getEquippedCurios);
    }

    public IItemHandlerModifiable requireEquipmentHandler() {
        return requireInventory().getEquippedCurios();
    }

    public boolean isEquippedItem(Item item) {
        return findInventory().map(handler -> handler.isEquipped(item)).orElse(false);
    }

    public boolean isEquippedWhere(Predicate<ItemStack> filter) {
        return findInventory().map(handler -> handler.isEquipped(filter)).orElse(false);
    }

    public Optional<SlotResult> findFirstByItem(Item item) {
        return findInventory().flatMap(handler -> handler.findFirstCurio(item));
    }

    public Optional<SlotResult> findFirstWhere(Predicate<ItemStack> filter) {
        return findInventory().flatMap(handler -> handler.findFirstCurio(filter));
    }

    public List<SlotResult> findByItem(Item item) {
        return findInventory().map(handler -> handler.findCurios(item)).orElse(List.of());
    }

    public List<SlotResult> findWhere(Predicate<ItemStack> filter) {
        return findInventory().map(handler -> handler.findCurios(filter)).orElse(List.of());
    }

    public List<SlotResult> findInSlots(String... slots) {
        return findInventory().map(handler -> handler.findCurios(slots)).orElse(List.of());
    }

    public Optional<SlotResult> findAt(String slot, int index) {
        if (index < 0) return Optional.empty();
        return findInventory().flatMap(handler -> handler.findCurio(slot, index));
    }

    public ItemStack getEquippedStack(String slot, int index) {
        return findAt(slot, index).map(SlotResult::stack).orElse(ItemStack.EMPTY);
    }

    public void setEquippedStack(String slot, int index, ItemStack stack) {
        if (index < 0) throw new IllegalArgumentException("Slot index must be non-negative");
        requireInventory().setEquippedCurio(slot, index, stack);
    }

    /**
     * 使用修饰符的来源槽位生成标识，来源不必与容量变化的目标槽位相同。
     */
    public ResourceLocation slotId(String slot, int index) {
        if (index < 0) throw new IllegalArgumentException("Slot index must be non-negative");
        return CuriosApi.getSlotId(new SlotContext(slot, entity, index, false, true));
    }

    public void addPermanentSlotModifier(String slot, ResourceLocation identifier, double amount, AttributeModifier.Operation operation) {
        requireInventory().addPermanentSlotModifier(slot, identifier, amount, operation);
    }

    public void addTransientSlotModifier(String slot, ResourceLocation identifier, double amount, AttributeModifier.Operation operation) {
        requireInventory().addTransientSlotModifier(slot, identifier, amount, operation);
    }

    public void removeSlotModifier(String slot, ResourceLocation identifier) {
        requireInventory().removeSlotModifier(slot, identifier);
    }

    public void addPermanentSlotModifiers(Multimap<String, AttributeModifier> modifiers) {
        requireInventory().addPermanentSlotModifiers(modifiers);
    }

    public void addTransientSlotModifiers(Multimap<String, AttributeModifier> modifiers) {
        requireInventory().addTransientSlotModifiers(modifiers);
    }

    public void removeSlotModifiers(Multimap<String, AttributeModifier> modifiers) {
        requireInventory().removeSlotModifiers(modifiers);
    }

    public void clearSlotModifiers() {
        requireInventory().clearSlotModifiers();
    }

    public Multimap<String, AttributeModifier> getAllSlotModifiers() {
        return findInventory().map(ICuriosItemHandler::getModifiers).orElse(ImmutableMultimap.of());
    }

    public Map<ResourceLocation, AttributeModifier> getSlotModifiers(String slot) {
        return findSlotHandler(slot).map(ICurioStacksHandler::getModifiers).orElse(Map.of());
    }

    public Set<AttributeModifier> getPermanentSlotModifiers(String slot) {
        return findSlotHandler(slot).map(ICurioStacksHandler::getPermanentModifiers).orElse(Set.of());
    }

    public Collection<AttributeModifier> getSlotModifiersByOperation(String slot, AttributeModifier.Operation operation) {
        return findSlotHandler(slot).map(handler -> handler.getModifiersByOperation(operation)).orElse(List.of());
    }
}
