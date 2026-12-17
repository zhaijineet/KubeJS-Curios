package net.zhaiji.kubejscurios.kubejs;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import dev.latvian.mods.kubejs.client.ClientInitEventJS;
import dev.latvian.mods.kubejs.entity.LivingEntityEventJS;
import net.minecraft.util.Tuple;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;
import net.zhaiji.kubejscurios.curios.CurioRenderer;
import net.zhaiji.kubejscurios.curios.ScriptRenderers;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class KubeJSCuriosEventJS {
    public static class RegisterRenderer extends ClientInitEventJS {
        public void register(Item item, Consumer<CurioRenderer.RenderContext> renderer) {
            ScriptRenderers.register(item, renderer);
        }

        public void remove(Item item) {
            ScriptRenderers.remove(item);
        }
    }

    public static class CurioAttributeModifier extends LivingEntityEventJS {
        private final CurioAttributeModifierEvent event;
        public final ItemStack stack;
        public final SlotContext slotContext;
        public final UUID uuid;
        public final Multimap<Attribute, AttributeModifier> originalModifiers;

        public CurioAttributeModifier(CurioAttributeModifierEvent event) {
            this.event = event;
            this.stack = event.getItemStack();
            this.slotContext = event.getSlotContext();
            this.uuid = event.getUuid();
            this.originalModifiers = event.getModifiers();
        }

        public CurioAttributeModifier(ItemStack stack, SlotContext slotContext, UUID uuid, Multimap<Attribute, AttributeModifier> modifiers) {
            this(new CurioAttributeModifierEvent(stack, slotContext, uuid, modifiers));
        }

        @Override
        public LivingEntity getEntity() {
            return this.slotContext.entity();
        }

        public Multimap<Attribute, AttributeModifier> getModifiers() {
            return this.event.getModifiers();
        }

        public boolean addModifier(Attribute attribute, AttributeModifier modifier) {
            return this.event.addModifier(attribute, modifier);
        }

        public boolean removeModifier(Attribute attribute, AttributeModifier modifier) {
            return this.event.removeModifier(attribute, modifier);
        }

        public Collection<AttributeModifier> removeAttribute(Attribute attribute) {
            return this.event.removeAttribute(attribute);
        }

        public void clearModifiers() {
            this.event.clearModifiers();
        }
    }

    public static class CurioChange extends LivingEntityEventJS {
        private final LivingEntity entity;
        public final String slotType;
        public final int index;
        public final ItemStack oldStack;
        public final ItemStack newStack;

        public CurioChange(LivingEntity entity, String slotType, int index, ItemStack oldStack, ItemStack newStack) {
            this.entity = entity;
            this.slotType = slotType;
            this.index = index;
            this.oldStack = oldStack;
            this.newStack = newStack;
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }
    }

    public static class CurioDrops extends LivingEntityEventJS {
        private final LivingEntity entity;
        public final DamageSource source;
        public final Collection<ItemEntity> drops;
        public final int lootingLevel;
        public final boolean recentlyHit;
        public final ICuriosItemHandler curioHandler;

        public CurioDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit, ICuriosItemHandler curioHandler) {
            this.entity = entity;
            this.source = source;
            this.drops = drops;
            this.lootingLevel = lootingLevel;
            this.recentlyHit = recentlyHit;
            this.curioHandler = curioHandler;
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }
    }

    public static class CurioEquip extends LivingEntityEventJS {
        private final LivingEntity entity;
        public final SlotContext slotContext;
        public final ItemStack stack;
        public Event.Result result;

        public CurioEquip(LivingEntity entity, SlotContext slotContext, ItemStack stack, Event.Result result) {
            this.entity = entity;
            this.slotContext = slotContext;
            this.stack = stack;
            this.result = result;
        }

        public CurioEquip(LivingEntity entity, SlotContext slotContext, ItemStack stack) {
            this(entity, slotContext, stack, Event.Result.DEFAULT);
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        public void setResult(Event.Result result) {
            this.result = result;
        }
    }

    public static class CurioUnequip extends LivingEntityEventJS {
        private final LivingEntity entity;
        public final SlotContext slotContext;
        public final ItemStack stack;
        public Event.Result result;

        public CurioUnequip(LivingEntity entity, SlotContext slotContext, ItemStack stack, Event.Result result) {
            this.entity = entity;
            this.slotContext = slotContext;
            this.stack = stack;
            this.result = result;
        }

        public CurioUnequip(LivingEntity entity, SlotContext slotContext, ItemStack stack) {
            this(entity, slotContext, stack, Event.Result.DEFAULT);
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        public void setResult(Event.Result result) {
            this.result = result;
        }
    }

    public static class DropRules extends LivingEntityEventJS {
        private final DropRulesEvent event;
        private final LivingEntity entity;
        public final DamageSource source;
        public final int lootingLevel;
        public final boolean recentlyHit;
        public final ICuriosItemHandler curioHandler;
        public final List<Tuple<Predicate<ItemStack>, ICurio.DropRule>> overrides;

        public DropRules(DropRulesEvent event) {
            this.event = event;
            this.entity = event.getEntity();
            this.source = event.getSource();
            this.lootingLevel = event.getLootingLevel();
            this.recentlyHit = event.isRecentlyHit();
            this.curioHandler = event.getCurioHandler();
            this.overrides = new Overrides(event);
        }

        public DropRules(LivingEntity entity, DamageSource source, int lootingLevel, boolean recentlyHit, ICuriosItemHandler curioHandler) {
            this(new DropRulesEvent(entity, curioHandler, source, lootingLevel, recentlyHit));
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        public void addOverride(Predicate<ItemStack> predicate, ICurio.DropRule dropRule) {
            this.event.addOverride(predicate, dropRule);
        }

        private static class Overrides extends AbstractList<Tuple<Predicate<ItemStack>, ICurio.DropRule>> {
            private final DropRulesEvent event;

            private Overrides(DropRulesEvent event) {
                this.event = event;
            }

            @Override
            public Tuple<Predicate<ItemStack>, ICurio.DropRule> get(int index) {
                return this.event.getOverrides().get(index);
            }

            @Override
            public int size() {
                return this.event.getOverrides().size();
            }

            @Override
            public boolean add(Tuple<Predicate<ItemStack>, ICurio.DropRule> element) {
                this.event.addOverride(element.getA(), element.getB());
                return true;
            }
        }
    }

    public static class SlotModifiersUpdated extends LivingEntityEventJS {
        private final LivingEntity entity;
        private final Set<String> types;

        public SlotModifiersUpdated(LivingEntity entity, Set<String> types) {
            this.entity = entity;
            this.types = types;
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        public Set<String> getTypes() {
            return ImmutableSet.copyOf(this.types);
        }
    }
}
