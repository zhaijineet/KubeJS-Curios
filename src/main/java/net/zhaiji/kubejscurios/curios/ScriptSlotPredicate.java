package net.zhaiji.kubejscurios.curios;

import top.theillusivec4.curios.api.common.slot.SlotTypePredicate;

/**
 * 脚本属性只按槽位名筛选。同一属性和ID在Curios事件中只能对应一条记录。
 */
public interface ScriptSlotPredicate {
    static SlotTypePredicate of(String... slots) {
        if (slots.length == 0) return SlotTypePredicate.ANY;
        var predicate = SlotTypePredicate.builder().withId(slots).build();
        if (slots.length > 1) {
            ((ScriptSlotPredicate) (Object) predicate).kubejs_curios$matchAnyId();
        }
        return predicate;
    }

    void kubejs_curios$matchAnyId();
}
