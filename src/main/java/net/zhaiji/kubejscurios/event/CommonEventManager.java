package net.zhaiji.kubejscurios.event;

import net.neoforged.bus.api.IEventBus;

public class CommonEventManager {
    public static void init(IEventBus modBus, IEventBus gameBus) {
        gameBusListener(gameBus);
    }

    public static void gameBusListener(IEventBus gameBus) {
        gameBus.addListener(CommonEventHandler::handlerDefaultDataComponentsBoundEvent);
        gameBus.addListener(CommonEventHandler::handlerCurioAttributeModifierEvent);
        gameBus.addListener(CommonEventHandler::handlerCurioCanEquipEvent);
        gameBus.addListener(CommonEventHandler::handlerCurioCanUnequipEvent);
        gameBus.addListener(CommonEventHandler::handlerCurioChangeEvent$Item);
        gameBus.addListener(CommonEventHandler::handlerCurioChangeEvent$State);
        gameBus.addListener(CommonEventHandler::handlerCurioDropsEvent);
        gameBus.addListener(CommonEventHandler::handlerDropRulesEvent);
        gameBus.addListener(CommonEventHandler::handlerSlotModifiersUpdatedEvent);
    }
}
