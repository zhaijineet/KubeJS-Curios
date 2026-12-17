package net.zhaiji.kubejscurios.event;

import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEventJS;
import net.zhaiji.kubejscurios.kubejs.KubeJSCuriosEvents;
import top.theillusivec4.curios.api.event.*;

public class EventHandler {
    public static void addForgeBusListener(IEventBus forgeEventBus) {
        forgeEventBus.addListener(EventHandler::CurioAttributeModifierEvent);
        forgeEventBus.addListener(EventHandler::CurioChangeEvent);
        forgeEventBus.addListener(EventHandler::CurioDropsEvent);
        forgeEventBus.addListener(EventHandler::CurioEquipEvent);
        forgeEventBus.addListener(EventHandler::CurioUnequipEvent);
        forgeEventBus.addListener(EventHandler::DropRulesEvent);
        forgeEventBus.addListener(EventHandler::SlotModifiersUpdatedEvent);
    }

    private static ScriptType scriptType(LivingEntity entity) {
        return entity != null && !entity.level().isClientSide() ? ScriptType.SERVER : ScriptType.CLIENT;
    }

    public static void CurioAttributeModifierEvent(CurioAttributeModifierEvent event) {
        KubeJSCuriosEvents.ATTRIBUTE_MODIFIER.post(
                scriptType(event.getSlotContext().entity()),
                new KubeJSCuriosEventJS.CurioAttributeModifier(event)
        );
    }

    public static void CurioChangeEvent(CurioChangeEvent event) {
        KubeJSCuriosEvents.CHANGE.post(
                new KubeJSCuriosEventJS.CurioChange(
                        event.getEntity(),
                        event.getIdentifier(),
                        event.getSlotIndex(),
                        event.getFrom(),
                        event.getTo()
                )
        );
    }

    public static void CurioDropsEvent(CurioDropsEvent event) {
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

    public static void CurioEquipEvent(CurioEquipEvent event) {
        KubeJSCuriosEventJS.CurioEquip evt = new KubeJSCuriosEventJS.CurioEquip(
                event.getEntity(),
                event.getSlotContext(),
                event.getStack(),
                event.getResult()
        );
        KubeJSCuriosEvents.EQUIP.post(scriptType(event.getEntity()), evt);
        if (evt.result != null) {
            event.setResult(evt.result);
        }
    }

    public static void CurioUnequipEvent(CurioUnequipEvent event) {
        KubeJSCuriosEventJS.CurioUnequip evt = new KubeJSCuriosEventJS.CurioUnequip(
                event.getEntity(),
                event.getSlotContext(),
                event.getStack(),
                event.getResult()
        );
        KubeJSCuriosEvents.UNEQUIP.post(scriptType(event.getEntity()), evt);
        if (evt.result != null) {
            event.setResult(evt.result);
        }
    }

    public static void DropRulesEvent(DropRulesEvent event) {
        KubeJSCuriosEvents.DROP_RULES.post(new KubeJSCuriosEventJS.DropRules(event));
    }

    public static void SlotModifiersUpdatedEvent(SlotModifiersUpdatedEvent event) {
        KubeJSCuriosEvents.SLOT_MODIFIER_UPDATED.post(
                scriptType(event.getEntity()),
                new KubeJSCuriosEventJS.SlotModifiersUpdated(
                        event.getEntity(),
                        event.getTypes()
                )
        );
    }
}
