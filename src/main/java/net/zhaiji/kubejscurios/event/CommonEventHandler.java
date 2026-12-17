package net.zhaiji.kubejscurios.event;

import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;
import net.zhaiji.kubejscurios.curios.CurioCapabilities;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEventJS;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEvents;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.event.CurioCanUnequipEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.CurioDropsEvent;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.event.SlotModifiersUpdatedEvent;

public class CommonEventHandler {
    private static ScriptType scriptType(LivingEntity entity) {
        return entity != null && !entity.level().isClientSide() ? ScriptType.SERVER : ScriptType.CLIENT;
    }

    public static void handlerDefaultDataComponentsBoundEvent(DefaultDataComponentsBoundEvent event) {
        CurioCapabilities.bind(event.shouldUpdateStaticData());
    }

    /**
     * 属性事件不再携带佩戴者与槽位，改按当前逻辑端分发脚本。
     */
    public static void handlerCurioAttributeModifierEvent(CurioAttributeModifierEvent event) {
        KubeJSCuriosEvents.ATTRIBUTE_MODIFIER.post(
                EffectiveSide.get().isServer() ? ScriptType.SERVER : ScriptType.CLIENT,
                new KubeJSCuriosEventJS.CurioAttributeModifier(event)
        );
    }

    public static void handlerCurioCanEquipEvent(CurioCanEquipEvent event) {
        KubeJSCuriosEventJS.CurioCanEquip evt = new KubeJSCuriosEventJS.CurioCanEquip(
                event.getEntity(),
                event.getSlotContext(),
                event.getStack(),
                event.getEquipResult()
        );
        KubeJSCuriosEvents.CAN_EQUIP.post(scriptType(event.getEntity()), evt);
        if (evt.result != null) {
            event.setEquipResult(evt.result);
        }
    }

    public static void handlerCurioCanUnequipEvent(CurioCanUnequipEvent event) {
        KubeJSCuriosEventJS.CurioCanUnequip evt = new KubeJSCuriosEventJS.CurioCanUnequip(
                event.getEntity(),
                event.getSlotContext(),
                event.getStack(),
                event.getUnequipResult()
        );
        KubeJSCuriosEvents.CAN_UNEQUIP.post(scriptType(event.getEntity()), evt);
        if (evt.result != null) {
            event.setUnequipResult(evt.result);
        }
    }

    public static void handlerCurioChangeEvent$Item(CurioChangeEvent.Item event) {
        postChange(event);
    }

    public static void handlerCurioChangeEvent$State(CurioChangeEvent.State event) {
        postChange(event);
    }

    private static void postChange(CurioChangeEvent event) {
        KubeJSCuriosEvents.CHANGE.post(
                new KubeJSCuriosEventJS.CurioChange(
                        event.getEntity(),
                        event.getSlotContext().identifier(),
                        event.getSlotContext().index(),
                        event.getFrom(),
                        event.getTo()
                )
        );
    }

    public static void handlerCurioDropsEvent(CurioDropsEvent event) {
        EventResult eventResult = KubeJSCuriosEvents.DROPS.post(
                new KubeJSCuriosEventJS.CurioDrops(
                        event.getEntity(),
                        event.getSource(),
                        event.getDrops(),
                        event.getLootingLevel(),
                        event.isRecentlyHit(),
                        event.getCurioHandler()
                )
        );
        if (eventResult.interruptFalse()) {
            event.setCanceled(true);
        }
    }

    public static void handlerDropRulesEvent(DropRulesEvent event) {
        KubeJSCuriosEvents.DROP_RULES.post(new KubeJSCuriosEventJS.DropRules(event));
    }

    public static void handlerSlotModifiersUpdatedEvent(SlotModifiersUpdatedEvent event) {
        KubeJSCuriosEvents.SLOT_MODIFIER_UPDATED.post(
                scriptType(event.getEntity()),
                new KubeJSCuriosEventJS.SlotModifiersUpdated(
                        event.getEntity(),
                        event.getTypes()
                )
        );
    }
}
