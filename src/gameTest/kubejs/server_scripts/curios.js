ServerEvents.generateData('after_mods', event => {
    event.addCurioSlot('test_ring').size(2)
    event.addCurioEntity('test_player').entities('minecraft:player').slots('test_ring')

    let previous = event.addCurioSlot('test_charm').size(10)
    event.addCurioSlot('test_charm', {size: 4, operation: 'SET', validators: ['curios:tag']})
    previous.size(7)
    event.addCurioEntity('test_pig', {entities: ['minecraft:pig'], slots: ['test_charm']})

    event.addCurioSlot('test_belt')
        .size(1).size(2).operation('add').order(37).replace(true)
        .icon('kubejs:slot/belt').validators('curios:tag', 'curios:all').validators('curios:tag')
        .dropRule('always_keep').renderToggle(false).addCosmetic(true).useNativeGui(false)
    event.addCurioEntity('test_mobs')
        .entities('minecraft:cow', 'minecraft:sheep').entities('minecraft:cow').player()
        .slots('test_belt').slots('test_belt', 'test_charm').replace(false)
    event.addCurioEntity('test_raiders').entityTags('minecraft:raiders').slots('test_belt')
})

ServerEvents.tags('item', event => {
    event.addCurioTag('test_ring', 'kubejs:scripted_ring', 'minecraft:amethyst_shard', 'minecraft:quartz').add('minecraft:gold_ingot')
    event.addCurioTag('test_charm', 'minecraft:gold_ingot')
    event.addCurioTag('test_ring', 'minecraft:copper_ingot')
    event.addCurioTag('test_charm', 'minecraft:copper_ingot')
    event.addCurioTag('test_belt', 'minecraft:copper_ingot')
})

CuriosJSEvents.change(event => {
    if (event.slotType !== 'test_ring' || event.index !== 0) return
    if (event.oldStack.id !== 'minecraft:quartz' && event.newStack.id !== 'minecraft:quartz') return
    let data = event.entity.getPersistentData()
    data.putInt('changes', data.getIntOr('changes', 0) + 1)
})

CuriosJSEvents.attributeModifier(event => {
    if (event.stack.id === 'minecraft:gold_ingot' && event.stack.getCount() === 2) {
        event.clearModifiers()
    }
})

CuriosJSEvents.dropRules(event => {
    event.addOverride(stack => stack.id === 'minecraft:gold_ingot', 'always_keep')
    if (!event.recentlyHit) return

    let access = event.entity.curios()
    let slot = 'test_ring'
    let item = 'minecraft:amethyst_shard'
    let matches = stack => stack.id === item
    if (!access.isEquippedItem(item) || !access.isEquippedWhere(matches)) throw Error('equipment lookup')
    if (access.findByItem(item).size() !== 1 || access.findWhere(matches).size() !== 1) throw Error('item or predicate query')
    if (access.findInSlots(slot, 'missing').size() !== 1 || access.getEquippedStack(slot, 0).id !== item) throw Error('slot query')
    if (access.getSlotCount(slot) !== 2 || access.getTotalSlotCount() < 2 || !event.entity.hasCuriosInventory()) throw Error('inventory')

    let first = access.slotId(slot, 0)
    let second = access.slotId(slot, 1)
    access.addPermanentSlotModifier(slot, first, 1, 'add_value')
    access.addTransientSlotModifier(slot, second, 1, 'add_value')
    if (access.getSlotCount(slot) !== 4) throw Error('two source slots')
    access.removeSlotModifier(slot, first)
    if (access.getSlotCount(slot) !== 3) throw Error('removed wrong number of sources')
    access.removeSlotModifier(slot, second)
    if (access.getSlotCount(slot) !== 2) throw Error('remaining slot modifier')
    event.addOverride(matches, 'always_keep')
})
