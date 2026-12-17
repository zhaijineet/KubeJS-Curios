package net.zhaiji.kubejscurios;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.zhaiji.kubejscurios.curios.KubeJSCuriosHelper;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEventJS;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.common.data.CuriosSlotResources;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@EventBusSubscriber(modid = KubeJSCurios.MODID)
public class CurioGameTests {
    private record TestCase(String name, Consumer<GameTestHelper> function) {
    }

    private static final List<TestCase> TESTS = List.of(
            new TestCase("script_registration", CurioGameTests::scriptRegistration),
            new TestCase("script_helper", CurioGameTests::scriptHelper),
            new TestCase("equipment_changes", CurioGameTests::equipmentChanges),
            new TestCase("independent_slot_modifiers", CurioGameTests::independentSlotModifiers),
            new TestCase("generated_curio_data", CurioGameTests::generatedCurioData),
            new TestCase("modifier_slot_filter", CurioGameTests::modifierSlotFilter),
            new TestCase("foreign_provider", CurioGameTests::foreignProvider)
    );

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
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(CuriosCapability.ITEM, (stack, context) -> new OriginalCurio(stack), Items.GOLD_INGOT, Items.COPPER_INGOT);
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            for (TestCase test : TESTS) {
                helper.register(id(test.name()), test.function());
            }
        });
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"), new TestEnvironmentDefinition.AllOf(List.of()));
        for (TestCase test : TESTS) {
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 100, 1, true);
            ResourceKey<Consumer<GameTestHelper>> function = ResourceKey.create(Registries.TEST_FUNCTION, id(test.name()));
            event.registerTest(id(test.name()), testData -> new FunctionGameTestInstance(function, testData), data);
        }
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(KubeJSCurios.MODID, name);
    }

    private static Player mockPlayer(GameTestHelper helper) {
        // GameTestServer不是专用服务器也没有客户端。模拟Curios的槽位同步，否则它会跳过装备更新。
        if (helper.getLevel().getServer() instanceof GameTestServer) {
            CuriosSlotResources.CLIENT.setSlots(CuriosSlotResources.SERVER.getSlots());
            CuriosSlotResources.CLIENT.setAllEntitySlots(CuriosSlotResources.SERVER.getAllEntitySlots());
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        // 模拟玩家不走登录流程，按Curios的玩家同步流程加载槽位配置。
        CuriosApi.getCuriosInventory(player).orElseThrow().loadDatapacks();
        return player;
    }

    private static ICurio curio(ItemStack stack) {
        return CuriosApi.getCurio(stack).orElseThrow(() -> new AssertionError("Missing capability for " + stack));
    }

    private static int attackSpeedModifiers(SlotContext context, ItemStack stack) {
        List<AttributeModifier> modifiers = new ArrayList<>();
        ICurioItem.getAttributeModifiers(stack).forEach(context, (attribute, modifier) -> {
            if (attribute.value() == Attributes.ATTACK_SPEED.value()) {
                modifiers.add(modifier);
            }
        });
        return modifiers.size();
    }

    public static void scriptRegistration(GameTestHelper helper) {
        ItemStack ring = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("kubejs", "scripted_ring")));
        SlotContext context = new SlotContext("test_ring", mockPlayer(helper), 0, false, true);
        ICurio scripted = curio(ring);
        helper.assertTrue(!scripted.canEquip(context) && scripted.canEquipFromUse(context), "lost inherited callbacks");
        scripted.onEquip(context, ItemStack.EMPTY);
        helper.assertTrue(ring.getCount() == 3, "expected original and appended equip once each");
        ItemStack legacy = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("kubejs", "legacy_ring")));
        helper.assertTrue(!curio(legacy).canUnequip(context) && curio(legacy).canEquipFromUse(context), "legacy API");
        ItemStack wrapped = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("kubejs", "wrapped_ring")));
        helper.assertTrue(!curio(wrapped).canEquip(context) && !curio(wrapped).canEquipFromUse(context), "registration wrap defaults");
        helper.assertTrue(!curio(new ItemStack(Items.COPPER_INGOT)).canEquipFromUse(context), "shared set retained foreign callback");
        helper.assertTrue(!curio(new ItemStack(Items.DIAMOND)).canUnequip(context), "wrap on plain item");
        ICurio replaced = curio(new ItemStack(Items.IRON_INGOT));
        helper.assertTrue(replaced.canEquip(context) && !replaced.canUnequip(context), "set must reset previous wrappers");
        ItemStack conditional = new ItemStack(Items.EMERALD);
        var initial = CuriosApi.getCurio(conditional);
        helper.assertTrue(initial.isPresent(), "missing enabled capability");
        conditional.grow(1);
        helper.assertTrue(CuriosApi.getCurio(conditional).isEmpty(), "disabled capability still present");
        helper.assertTrue(CuriosApi.getCurio(new ItemStack(Items.STICK)).isEmpty(), "unrelated item acquired capability");
        helper.succeed();
    }

    public static void scriptHelper(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        KubeJSCuriosHelper legacy = (KubeJSCuriosHelper) player;
        var access = legacy.curios();
        ItemStack ring = new ItemStack(Items.AMETHYST_SHARD);
        access.setEquippedStack("test_ring", 0, ring);
        var rules = new DropRulesEvent(player, access.requireInventory(), player.damageSources().generic(), 0, true);
        NeoForge.EVENT_BUS.post(rules);
        helper.assertTrue(rules.getOverrides().stream().anyMatch(entry -> entry.getA().test(ring)), "script helper did not finish");
        helper.assertTrue(access.getSlotModifiers("test_ring").isEmpty(), "capacity modifier leaked");
        helper.assertTrue(access.findAt("test_ring", -1).isEmpty() && access.getSlotCount("missing") == 0, "invalid slot lookup");
        helper.assertTrue(access.requireResourceHandler().size() == access.getTotalSlotCount(), "missing transfer slots");
        helper.assertTrue(legacy.getCuriosStack("test_ring", 0).getItem() == Items.AMETHYST_SHARD, "legacy stack getter");
        SlotContext context = new SlotContext("test_ring", player, 1, false, true);
        helper.assertTrue(access.slotId("test_ring", 1).equals(CuriosApi.getSlotId(context)), "helper did not use Curios ID");
        helper.succeed();
    }

    public static void equipmentChanges(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        var access = ((KubeJSCuriosHelper) player).curios();
        var data = player.kjs$getPersistentData();
        access.setEquippedStack("test_ring", 0, new ItemStack(Items.QUARTZ));
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(data.getIntOr("changes", 0) == 1, "equip must post change once");
        access.setEquippedStack("test_ring", 0, new ItemStack(Items.QUARTZ, 2));
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(data.getIntOr("changes", 0) == 2, "state must post change once");
        helper.assertTrue(data.getIntOr("stateChanges", 0) == 1, "missing or duplicate onStateChange");
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(data.getIntOr("changes", 0) == 2, "unchanged item posted change");
        access.setEquippedStack("test_ring", 0, ItemStack.EMPTY);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));
        helper.assertTrue(data.getIntOr("changes", 0) == 3, "unequip must post change once");
        helper.succeed();
    }

    public static void independentSlotModifiers(GameTestHelper helper) {
        Player player = mockPlayer(helper);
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

    public static void generatedCurioData(GameTestHelper helper) {
        ISlotType belt = Optional.ofNullable(CuriosSlotTypes.getSlotType("test_belt", false)).orElseThrow();
        helper.assertTrue(belt.getSize() == 3 && belt.getOrder() == 37, "size operation or order");
        helper.assertTrue(belt.getDropRule() == DropRule.ALWAYS_KEEP, "drop rule");
        helper.assertTrue(!belt.useNativeGui() && belt.hasCosmetic() && !belt.canToggleRendering(), "slot flags");
        helper.assertTrue(belt.getIcon().toString().equals("kubejs:slot/belt") && belt.getValidators().size() == 2, "slot resources");
        for (var entityType : List.of(EntityType.PLAYER, EntityType.COW, EntityType.SHEEP)) {
            var slots = CuriosSlotTypes.getDefaultEntitySlotTypes(entityType, false);
            helper.assertTrue(slots.containsKey("test_belt") && slots.containsKey("test_charm"), "missing assignment for " + entityType);
        }
        var pigSlots = CuriosSlotTypes.getDefaultEntitySlotTypes(EntityType.PIG, false);
        helper.assertTrue(pigSlots.get("test_charm").getSize() == 4, "JSON definition overwritten by previous builder");
        helper.assertTrue(CuriosSlotTypes.getDefaultEntitySlotTypes(EntityType.PILLAGER, false).containsKey("test_belt"), "missing raiders tag assignment");
        helper.succeed();
    }

    public static void modifierSlotFilter(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        ItemStack item = new ItemStack(Items.COPPER_INGOT);
        var speed = Attributes.ATTACK_SPEED;
        var modifier = new AttributeModifier(id("filtered"), 2, AttributeModifier.Operation.ADD_VALUE);
        var event = new KubeJSCuriosEventJS.CurioAttributeModifier(new CurioAttributeModifierEvent(item, CurioAttributeModifiers.EMPTY));
        helper.assertTrue(event.addModifier(speed, modifier, "test_ring", "test_charm"), "missing event modifier");
        var filter = event.getImmutableModifiers().getFirst().slotType();
        helper.assertTrue(filter.matches("test_ring") && filter.matches("test_charm") && !filter.matches("test_belt"), "event slot filter");
        event.replaceModifier(speed, modifier, "test_belt", "test_charm");
        filter = event.getImmutableModifiers().getFirst().slotType();
        helper.assertTrue(filter.matches("test_belt") && filter.matches("test_charm") && !filter.matches("test_ring"), "replacement slot filter");
        helper.assertTrue(event.removeModifier(speed, modifier) && event.getImmutableModifiers().isEmpty(), "event remove by ID");
        var defaults = ICurioItem.getAttributeModifiers(item);
        helper.assertTrue(attackSpeedModifiers(new SlotContext("test_ring", player, 0, false, true), item) == 1
                && attackSpeedModifiers(new SlotContext("test_charm", player, 0, false, true), item) == 1
                && attackSpeedModifiers(new SlotContext("test_belt", player, 0, false, true), item) == 0, "capability slot filter");
        var nativeEvent = new CurioAttributeModifierEvent(item, defaults);
        helper.assertTrue(nativeEvent.removeModifier(speed, modifier.id()) && nativeEvent.getImmutableModifiers().isEmpty(), "duplicate filtered ID");
        helper.succeed();
    }

    public static void foreignProvider(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        KubeJSCuriosHelper inventory = (KubeJSCuriosHelper) player;
        helper.assertTrue(inventory.getCuriosSlotCount("test_ring") == 2, "missing generated slots");
        ItemStack glove = new ItemStack(Items.GOLD_INGOT);
        SlotContext first = new SlotContext("test_ring", player, 0, false, true);
        SlotContext second = new SlotContext("test_ring", player, 1, false, true);
        helper.assertTrue(CuriosApi.isStackValid(first, glove), "missing slot tag");
        helper.assertTrue(curio(glove).canEquipFromUse(first), "lost original provider callback");
        helper.assertTrue(attackSpeedModifiers(first, glove) == 1, "missing attack speed");
        var modifiers = ICurioItem.getAttributeModifiers(glove);
        helper.assertTrue(attackSpeedModifiers(new SlotContext("test_charm", player, 0, false, true), glove) == 1,
                "missing modifier on second slot type");
        var event = new CurioAttributeModifierEvent(glove, modifiers);
        Identifier gloveId = Identifier.fromNamespaceAndPath("kubejs", "glove");
        helper.assertTrue(event.removeModifier(Attributes.ATTACK_SPEED, gloveId), "missing glove modifier ID");
        helper.assertTrue(event.getImmutableModifiers().stream().noneMatch(entry -> entry.modifier().id().equals(gloveId)),
                "removing the glove ID left a duplicate in another slot type");
        ItemStack cleared = glove.copy();
        cleared.setCount(2);
        helper.assertTrue(attackSpeedModifiers(second, cleared) == 0, "attribute event failed to edit native result");
        var rules = new DropRulesEvent(player, inventory.getCuriosInventory(), player.damageSources().generic(), 0, false);
        NeoForge.EVENT_BUS.post(rules);
        helper.assertTrue(rules.getOverrides().stream().anyMatch(entry -> entry.getA().test(glove) && entry.getB() == DropRule.ALWAYS_KEEP), "drop override not applied");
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
