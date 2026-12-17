package net.zhaiji.kubejscurios;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.zhaiji.kubejscurios.curios.KubeJSCuriosHelper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;

@GameTestHolder(KubeJSCurios.MODID)
@PrefixGameTestTemplate(false)
@EventBusSubscriber(modid = KubeJSCurios.MODID, bus = EventBusSubscriber.Bus.MOD)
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
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerItem(CuriosCapability.ITEM, (stack, context) -> new OriginalCurio(stack), Items.GOLD_INGOT, Items.COPPER_INGOT);
    }

    private static ICurio curio(ItemStack stack) {
        return CuriosApi.getCurio(stack).orElseThrow(() -> new AssertionError("Missing capability for " + stack));
    }

    @GameTest(template = "empty")
    public static void scriptRegistration(GameTestHelper helper) {
        ItemStack ring = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("kubejs", "scripted_ring")));
        SlotContext context = new SlotContext("test_ring", helper.makeMockPlayer(GameType.SURVIVAL), 0, false, true);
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
        helper.assertTrue(!CuriosApi.getCurio(new ItemStack(Items.STICK)).isPresent(), "unrelated item acquired capability");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void scriptHelper(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        KubeJSCuriosHelper legacy = (KubeJSCuriosHelper) player;
        var access = legacy.curios();
        ItemStack ring = new ItemStack(Items.AMETHYST_SHARD);
        access.setEquippedStack("test_ring", 0, ring);
        var rules = new DropRulesEvent(player, access.requireInventory(), player.damageSources().generic(), 0, true);
        NeoForge.EVENT_BUS.post(rules);
        helper.assertTrue(rules.getOverrides().stream().anyMatch(entry -> entry.getA().test(ring)), "script helper did not finish");
        helper.assertTrue(access.getSlotModifiers("test_ring").isEmpty(), "capacity modifier leaked");
        helper.assertTrue(access.findAt("test_ring", -1).isEmpty() && access.getSlotCount("missing") == 0, "invalid slot lookup");
        helper.assertTrue(legacy.getCuriosStack("test_ring", 0).is(Items.AMETHYST_SHARD), "legacy stack getter");
        SlotContext context = new SlotContext("test_ring", player, 1, false, true);
        helper.assertTrue(access.slotId("test_ring", 1).equals(CuriosApi.getSlotId(context)), "helper did not use Curios ID");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void independentSlotModifiers(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        KubeJSCuriosHelper inventory = (KubeJSCuriosHelper) player;
        double base = player.getAttributeValue(Attributes.ATTACK_SPEED);
        inventory.setEquippedCurio("test_ring", 0, new ItemStack(Items.AMETHYST_SHARD));
        inventory.setEquippedCurio("test_ring", 1, new ItemStack(Items.AMETHYST_SHARD));
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == base + 2, "two modifiers must stack");
        inventory.setEquippedCurio("test_ring", 0, ItemStack.EMPTY);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == base + 1, "other slot lost its modifier");
        inventory.setEquippedCurio("test_ring", 1, ItemStack.EMPTY);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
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
        helper.assertTrue(CuriosApi.getEntitySlots(EntityType.PILLAGER, false).containsKey("test_belt"), "missing raiders tag assignment");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void foreignProvider(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        KubeJSCuriosHelper inventory = (KubeJSCuriosHelper) player;
        helper.assertTrue(inventory.getCuriosSlotCount("test_ring") == 2, "missing generated slots");
        ItemStack glove = new ItemStack(Items.GOLD_INGOT);
        SlotContext first = new SlotContext("test_ring", player, 0, false, true);
        SlotContext second = new SlotContext("test_ring", player, 1, false, true);
        helper.assertTrue(CuriosApi.isStackValid(first, glove), "missing slot tag");
        helper.assertTrue(curio(glove).canEquipFromUse(first), "lost original provider callback");
        var attributes = CuriosApi.getAttributeModifiers(first, CuriosApi.getSlotId(first), glove);
        helper.assertTrue(attributes.get(Attributes.ATTACK_SPEED).size() == 1, "missing attack speed");
        helper.assertTrue(CuriosApi.getAttributeModifiers(second, CuriosApi.getSlotId(second), glove).isEmpty(), "attribute event failed to edit native result");
        var rules = new DropRulesEvent(player, inventory.getCuriosInventory(), player.damageSources().generic(), 0, false);
        NeoForge.EVENT_BUS.post(rules);
        helper.assertTrue(rules.getOverrides().stream().anyMatch(entry -> entry.getA().test(glove) && entry.getB() == ICurio.DropRule.ALWAYS_KEEP), "drop override not applied");
        double before = player.getAttributeValue(Attributes.ATTACK_SPEED);
        inventory.setEquippedCurio("test_ring", 0, glove);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.ATTACK_SPEED) - before * 1.3) < 0.00001, "expected +30% speed");
        inventory.setEquippedCurio("test_ring", 0, ItemStack.EMPTY);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == before, "modifier remained after unequip");
        helper.succeed();
    }
}
