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
            CurioCapability.create().addAttribute('minecraft:generic.attack_speed', 'kubejs:stackable', 1, 'addition')
        )
    })
    event.modify('minecraft:quartz', item => {
        const attribute = 'minecraft:generic.attack_speed'
        const name = 'd146a95e-5ae5-4d88-a80c-c876cef77d91'
        const explicit = UUID.fromString('cc80613d-b10d-429b-9949-216955cf9977')
        item.setCurioCapability(
            CurioCapability.create()
                .addAttribute(attribute, name, 1, 'addition')
                .addAttributeWithUuid(attribute, name, 2, 'addition')
                .addAttributeWithUuid(attribute, explicit, 3, 'addition')
        )
    })
    event.modify('minecraft:diamond', item => {
        item.wrapCurioCapability(builder => builder.canUnequip(() => false))
    })
    const shared = CurioCapability.create().addAttribute('minecraft:generic.attack_speed', 'kubejs:glove', 0.3, 'multiply_base')
    event.modify('minecraft:gold_ingot', item => item.wrapCurioCapability(shared))
    event.modify('minecraft:copper_ingot', item => item.setCurioCapability(shared))
    event.modify('minecraft:iron_ingot', item => {
        item.wrapCurioCapability(CurioCapability.create().canEquip(() => false))
        item.setCurioCapability(CurioCapability.create().canUnequip(() => false))
    })
    event.modify('minecraft:emerald', item => {
        item.setCurioCapability(builder => builder.hasCurioCapability(stack => stack.getCount() === 1))
    })
})
