package net.zhaiji.kubejscurios;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.zhaiji.kubejscurios.curios.KubeJSCuriosHelper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.UUID;

@GameTestHolder(KubeJSCurios.MOD_ID)
@PrefixGameTestTemplate(false)
@Mod.EventBusSubscriber(modid = KubeJSCurios.MOD_ID)
public class CurioGameTests {
    private record OriginalCurio(ItemStack stack) implements ICurio {
        @Override
        public ItemStack getStack() {
            return stack;
        }

        @Override
        public boolean canEquipFromUse(SlotContext context) {
            return true;
        }
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<ItemStack> event) {
        if (event.getObject().is(Items.GOLD_INGOT) || event.getObject().is(Items.COPPER_INGOT)) {
            event.addCapability(CuriosCapability.ID_ITEM, CuriosApi.createCurioProvider(new OriginalCurio(event.getObject())));
        }
    }

    private static ICurio curio(ItemStack stack) {
        return CuriosApi.getCurio(stack).orElseThrow(() -> new AssertionError("Missing capability for " + stack));
    }

    @GameTest(template = "empty")
    public static void scriptRegistration(GameTestHelper helper) {
        ItemStack ring = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("kubejs", "scripted_ring")));
        SlotContext context = new SlotContext("test_ring", helper.makeMockPlayer(), 0, false, true);
        ICurio scripted = curio(ring);
        helper.assertTrue(!scripted.canEquip(context) && scripted.canEquipFromUse(context), "lost inherited callbacks");
        scripted.onEquip(context, ItemStack.EMPTY);
        helper.assertTrue(ring.getCount() == 3, "expected original and appended equip once each");
        ItemStack legacy = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("kubejs", "legacy_ring")));
        helper.assertTrue(!curio(legacy).canUnequip(context) && curio(legacy).canEquipFromUse(context), "legacy API");
        ItemStack wrapped = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("kubejs", "wrapped_ring")));
        helper.assertTrue(!curio(wrapped).canEquip(context) && !curio(wrapped).canEquipFromUse(context), "registration wrap defaults");
        helper.assertTrue(!curio(new ItemStack(Items.COPPER_INGOT)).canEquipFromUse(context), "shared set retained foreign callback");
        helper.assertTrue(!curio(new ItemStack(Items.DIAMOND)).canUnequip(context), "wrap on plain item");
        ICurio replaced = curio(new ItemStack(Items.IRON_INGOT));
        helper.assertTrue(replaced.canEquip(context) && !replaced.canUnequip(context), "set must reset previous wrappers");
        ItemStack conditional = new ItemStack(Items.EMERALD);
        var initial = CuriosApi.getCurio(conditional);
        helper.assertTrue(initial.isPresent(), "missing enabled capability");
        conditional.grow(1);
        helper.assertTrue(!CuriosApi.getCurio(conditional).isPresent(), "disabled capability still present");
        helper.assertTrue(!initial.isPresent(), "stale lazy capability");
        helper.assertTrue(!CuriosApi.getCurio(new ItemStack(Items.STICK)).isPresent(), "unrelated item acquired capability");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void scriptHelper(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KubeJSCuriosHelper legacy = (KubeJSCuriosHelper) player;
        var access = legacy.curios();
        ItemStack ring = new ItemStack(Items.AMETHYST_SHARD);
        access.setEquippedStack("test_ring", 0, ring);
        var rules = new DropRulesEvent(player, access.requireInventory(), player.damageSources().generic(), 0, true);
        MinecraftForge.EVENT_BUS.post(rules);
        helper.assertTrue(rules.getOverrides().stream().anyMatch(entry -> entry.getA().test(ring)), "script helper did not finish");
        helper.assertTrue(access.getSlotModifiers("test_ring").isEmpty(), "capacity modifier leaked");
        helper.assertTrue(access.findAt("test_ring", -1).isEmpty() && access.getSlotCount("missing") == 0, "invalid slot lookup");
        helper.assertTrue(legacy.getCuriosStack("test_ring", 0).is(Items.AMETHYST_SHARD), "legacy stack getter");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void slotAndExplicitUuids(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KubeJSCuriosHelper legacy = (KubeJSCuriosHelper) player;
        var access = legacy.curios();
        UUID text = UUID.fromString("d146a95e-5ae5-4d88-a80c-c876cef77d91");
        UUID object = UUID.fromString("cc80613d-b10d-429b-9949-216955cf9977");
        ICurio quartz = curio(new ItemStack(Items.QUARTZ));
        for (int index = 0; index < 2; index++) {
            SlotContext context = new SlotContext("test_ring", player, index, false, true);
            UUID slot = CuriosApi.getSlotUuid(context);
            helper.assertTrue(access.slotUuid("test_ring", index).equals(slot), "helper did not use Curios UUID");
            var modifiers = quartz.getAttributeModifiers(context, slot).get(Attributes.ATTACK_SPEED);
            helper.assertTrue(modifiers.size() == 3, "missing independent modifiers");
            helper.assertTrue(modifiers.stream().anyMatch(modifier -> modifier.getId().equals(slot) && modifier.getName().equals(text.toString()) && modifier.getAmount() == 1), "UUID-shaped name changed the slot ID");
            helper.assertTrue(modifiers.stream().anyMatch(modifier -> modifier.getId().equals(text) && modifier.getAmount() == 2), "explicit text UUID changed");
            helper.assertTrue(modifiers.stream().anyMatch(modifier -> modifier.getId().equals(object) && modifier.getAmount() == 3), "explicit UUID object changed");
        }
        int hash = "legacy".hashCode();
        UUID saved = new UUID(hash, hash);
        legacy.addCuriosSlotModifier("test_ring", "legacy", 1, AttributeModifier.Operation.ADDITION);
        helper.assertTrue(access.getSlotModifiers("test_ring").containsKey(saved), "legacy permanent ID changed");
        legacy.removeCuriosSlotModifier("test_ring", "legacy");
        helper.assertTrue(access.getSlotModifiers("test_ring").isEmpty(), "legacy permanent ID not removed");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void independentSlotModifiers(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KubeJSCuriosHelper inventory = (KubeJSCuriosHelper) player;
        double base = player.getAttributeValue(Attributes.ATTACK_SPEED);
        inventory.setEquippedCurio("test_ring", 0, new ItemStack(Items.AMETHYST_SHARD));
        inventory.setEquippedCurio("test_ring", 1, new ItemStack(Items.AMETHYST_SHARD));
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == base + 2, "two modifiers must stack");
        inventory.setEquippedCurio("test_ring", 0, ItemStack.EMPTY);
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == base + 1, "other slot lost its modifier");
        inventory.setEquippedCurio("test_ring", 1, ItemStack.EMPTY);
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == base, "last modifier remained");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void generatedCurioData(GameTestHelper helper) {
        var belt = CuriosApi.getSlot("test_belt", false).orElseThrow();
        helper.assertTrue(belt.getSize() == 3 && belt.getOrder() == 37, "size operation or order");
        helper.assertTrue(belt.getDropRule() == ICurio.DropRule.ALWAYS_KEEP, "drop rule");
        helper.assertTrue(!belt.useNativeGui() && belt.hasCosmetic() && !belt.canToggleRendering(), "slot flags");
        helper.assertTrue(belt.getIcon().toString().equals("kubejs:slot/belt") && belt.getValidators().size() == 2, "slot resources");
        for (var entityType : java.util.List.of(EntityType.PLAYER, EntityType.COW, EntityType.SHEEP)) {
            var slots = CuriosApi.getEntitySlots(entityType, false);
            helper.assertTrue(slots.containsKey("test_belt") && slots.containsKey("test_charm"), "missing assignment for " + entityType);
        }
        var pigSlots = CuriosApi.getEntitySlots(EntityType.PIG, false);
        helper.assertTrue(pigSlots.get("test_charm").getSize() == 4, "JSON definition overwritten by previous builder");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void foreignProvider(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KubeJSCuriosHelper inventory = (KubeJSCuriosHelper) player;
        helper.assertTrue(inventory.getCuriosSlotCount("test_ring") == 2, "missing generated slots");
        ItemStack glove = new ItemStack(Items.GOLD_INGOT);
        SlotContext first = new SlotContext("test_ring", player, 0, false, true);
        SlotContext second = new SlotContext("test_ring", player, 1, false, true);
        helper.assertTrue(CuriosApi.isStackValid(first, glove), "missing slot tag");
        helper.assertTrue(curio(glove).canEquipFromUse(first), "lost original provider callback");
        var attributes = CuriosApi.getAttributeModifiers(first, CuriosApi.getSlotUuid(first), glove);
        helper.assertTrue(attributes.get(Attributes.ATTACK_SPEED).size() == 1, "missing attack speed");
        helper.assertTrue(CuriosApi.getAttributeModifiers(second, CuriosApi.getSlotUuid(second), glove).isEmpty(), "attribute event failed to edit native result");
        var rules = new DropRulesEvent(player, inventory.getCuriosInventory(), player.damageSources().generic(), 0, false);
        MinecraftForge.EVENT_BUS.post(rules);
        helper.assertTrue(rules.getOverrides().stream().anyMatch(entry -> entry.getA().test(glove) && entry.getB() == ICurio.DropRule.ALWAYS_KEEP), "drop override not applied");
        double before = player.getAttributeValue(Attributes.ATTACK_SPEED);
        inventory.setEquippedCurio("test_ring", 0, glove);
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.ATTACK_SPEED) - before * 1.3) < 0.00001, "expected +30% speed");
        inventory.setEquippedCurio("test_ring", 0, ItemStack.EMPTY);
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == before, "modifier remained after unequip");
        helper.succeed();
    }
}
