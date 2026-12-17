let Attributes = Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes')

StartupEvents.registry('item', event => {
    event.create('scripted_ring').setCurioCapability(
        CurioCapability.create()
            .canEquip(() => false)
            .canEquipFromUse(() => true)
            .onEquip((context, previous, stack) => stack.setCount(2))
    )
    event.create('legacy_ring').attachCuriosCapability(
        CuriosJSCapabilityBuilder.create().canUnequip(() => false)
    )
    event.create('wrapped_ring').wrapCurioCapability(CurioCapability.create().canEquip(() => false))
})

ItemEvents.modification(event => {
    event.modify('kubejs:scripted_ring', item => {
        item.wrapCurioCapability(CurioCapability.create().afterEquip((context, previous, stack) => stack.grow(1)))
    })
    event.modify('minecraft:amethyst_shard', item => {
        item.setCurioCapability(
            CurioCapability.create().addAttribute('minecraft:attack_speed', 'kubejs:stackable', 1, 'add_value')
        )
    })
    event.modify('minecraft:quartz', item => {
        item.setCurioCapability(CurioCapability.create().onStateChange((ctx, previous, current) => {
            if (previous.getCount() !== 1 || current.getCount() !== 2) throw Error('incorrect state change')
            let data = ctx.entity().getPersistentData()
            data.putInt('stateChanges', data.getIntOr('stateChanges', 0) + 1)
        }))
    })
    event.modify('minecraft:diamond', item => {
        item.wrapCurioCapability(builder => builder.canUnequip(() => false))
    })
    let shared = CurioCapability.create().addAttribute('minecraft:attack_speed', 'kubejs:glove', 0.3, 'add_multiplied_base')
    event.modify('minecraft:gold_ingot', item => item.wrapCurioCapability(shared))
    event.modify('minecraft:copper_ingot', item => item.setCurioCapability(shared))
    event.modify('minecraft:copper_ingot', item => {
        item.wrapCurioCapability(CurioCapability.create().clearAttributes().modifyAttribute(c => {
            let slot = c.getSlotContext().identifier()
            if (slot === 'test_ring' || slot === 'test_charm') {
                c.modify(Attributes.ATTACK_SPEED, 'kubejs_curios:filtered', 2, 'add_value')
            }
        }))
    })
    event.modify('minecraft:iron_ingot', item => {
        item.wrapCurioCapability(CurioCapability.create().canEquip(() => false))
        item.setCurioCapability(CurioCapability.create().canUnequip(() => false))
    })
    event.modify('minecraft:emerald', item => {
        item.setCurioCapability(builder => builder.hasCurioCapability(stack => stack.getCount() === 1))
    })
})
