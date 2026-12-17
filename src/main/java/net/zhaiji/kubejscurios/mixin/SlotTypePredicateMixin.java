package net.zhaiji.kubejscurios.mixin;

import net.zhaiji.kubejscurios.curios.ScriptSlotPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.common.slot.SlotTypePredicate;
import top.theillusivec4.curios.api.type.ISlotType;

import java.util.List;

/**
 * Curios 15.0.0逐一要求槽位名等于所有ID。只修正脚本创建的多槽位条件。
 * TODO: 上游按withId的约定匹配任一名称后移除此兼容逻辑。
 */
@Mixin(value = SlotTypePredicate.class, remap = false)
public abstract class SlotTypePredicateMixin implements ScriptSlotPredicate {
    @Unique
    private boolean kubejs_curios$anyId;

    @Shadow
    public abstract List<String> id();

    @Override
    public void kubejs_curios$matchAnyId() {
        kubejs_curios$anyId = true;
    }

    @Inject(method = "matches(Ltop/theillusivec4/curios/api/type/ISlotType;)Z", at = @At("HEAD"), cancellable = true)
    private void kubejs_curios$matches(ISlotType slot, CallbackInfoReturnable<Boolean> cir) {
        if (kubejs_curios$anyId) cir.setReturnValue(id().contains(slot.getId()));
    }
}
