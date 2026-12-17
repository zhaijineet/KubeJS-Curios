package net.zhaiji.kubejscurios.kubejs;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import dev.latvian.mods.kubejs.client.ClientKubeEvent;
import dev.latvian.mods.kubejs.entity.KubeLivingEntityEvent;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.TriState;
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
import java.util.function.Consumer;
import java.util.function.Predicate;

public class KubeJSCuriosEventJS {
    public static class registerRenderer implements ClientKubeEvent {
        public void register(Item item, Consumer<CurioRenderer.RenderContext> renderer) {
            ScriptRenderers.register(item, renderer);
        }

        public void remove(Item item) {
            ScriptRenderers.remove(item);
        }
    }

    public static class CurioAttributeModifier implements KubeLivingEntityEvent {
        private final CurioAttributeModifierEvent event;
        public final ItemStack stack;
        public final SlotContext slotContext;
        public final ResourceLocation id;
        public final Multimap<Holder<Attribute>, AttributeModifier> originalModifiers;

        public CurioAttributeModifier(CurioAttributeModifierEvent event) {
            this.event = event;
            this.stack = event.getItemStack();
            this.slotContext = event.getSlotContext();
            this.id = event.getId();
            this.originalModifiers = event.getModifiers();
        }

        public CurioAttributeModifier(ItemStack stack, SlotContext slotContext, ResourceLocation id, Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
            this(new CurioAttributeModifierEvent(stack, slotContext, id, modifiers));
        }

        @Override
        public LivingEntity getEntity() {
            return this.slotContext.entity();
        }

        public Multimap<Holder<Attribute>, AttributeModifier> getModifiers() {
            return this.event.getModifiers();
        }

        public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier) {
            return this.event.addModifier(attribute, modifier);
        }

        public boolean removeModifier(Holder<Attribute> attribute, AttributeModifier modifier) {
            return this.event.removeModifier(attribute, modifier);
        }

        public Collection<AttributeModifier> removeAttribute(Holder<Attribute> attribute) {
            return this.event.removeAttribute(attribute);
        }

        public void clearModifiers() {
            this.event.clearModifiers();
        }
    }

    public static class CurioCanEquip implements KubeLivingEntityEvent {
        private final LivingEntity entity;
        public final SlotContext slotContext;
        public final ItemStack stack;
        public TriState result;

        public CurioCanEquip(LivingEntity entity, SlotContext slotContext, ItemStack stack, TriState result) {
            this.entity = entity;
            this.slotContext = slotContext;
            this.stack = stack;
            this.result = result;
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        public void setResult(TriState result) {
            this.result = result;
        }
    }

    public static class CurioCanUnequip implements KubeLivingEntityEvent {
        private final LivingEntity entity;
        public final SlotContext slotContext;
        public final ItemStack stack;
        public TriState result;

        public CurioCanUnequip(LivingEntity entity, SlotContext slotContext, ItemStack stack, TriState result) {
            this.entity = entity;
            this.slotContext = slotContext;
            this.stack = stack;
            this.result = result;
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        public void setResult(TriState result) {
            this.result = result;
        }
    }

    public static class CurioChange implements KubeLivingEntityEvent {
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

    public static class CurioDrops implements KubeLivingEntityEvent {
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

    public static class DropRules implements KubeLivingEntityEvent {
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

    public static class SlotModifiersUpdated implements KubeLivingEntityEvent {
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
