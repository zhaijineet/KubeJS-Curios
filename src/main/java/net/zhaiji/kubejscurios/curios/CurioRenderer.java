package net.zhaiji.kubejscurios.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.function.Consumer;

public class CurioRenderer implements ICurioRenderer {
    public Consumer<RenderContext> renderer;

    public CurioRenderer(Consumer<RenderContext> renderer) {
        this.renderer = renderer;
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int packedLight,
            S renderState,
            RenderLayerParent<S, M> renderLayerParent,
            EntityRendererProvider.Context rendererContext,
            float yRotation,
            float xRotation
    ) {
        this.renderer.accept(new RenderContext(
                stack,
                slotContext,
                poseStack,
                collector,
                packedLight,
                renderState,
                renderLayerParent,
                rendererContext,
                yRotation,
                xRotation
        ));
    }

    /**
     * 单次渲染回调的原生参数，以及基于提交节点的物品、方块绘制入口。
     */
    public static class RenderContext {
        private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

        public final ItemStack stack;
        public final SlotContext slotContext;
        /** 调用方已应用实体变换的姿态栈，也是submitItem、submitBlock的提交目标。 */
        public final PoseStack matrixStack;
        public final SubmitNodeCollector collector;
        public final int light;
        public final LivingEntityRenderState renderState;
        /** 父渲染器；回调执行时其模型已按当前renderState完成姿势设置。 */
        public final RenderLayerParent<?, ?> renderLayerParent;
        public final EntityRendererProvider.Context rendererContext;
        public final float yRotation;
        public final float xRotation;

        public RenderContext(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack matrixStack,
                SubmitNodeCollector collector,
                int light,
                LivingEntityRenderState renderState,
                RenderLayerParent<?, ?> renderLayerParent,
                EntityRendererProvider.Context rendererContext,
                float yRotation,
                float xRotation
        ) {
            this.stack = stack;
            this.slotContext = slotContext;
            this.matrixStack = matrixStack;
            this.collector = collector;
            this.light = light;
            this.renderState = renderState;
            this.renderLayerParent = renderLayerParent;
            this.rendererContext = rendererContext;
            this.yRotation = yRotation;
            this.xRotation = xRotation;
        }

        /**
         * 在当前姿态下提交物品模型，光照取当前帧的打包光照，覆盖层为NO_OVERLAY。
         */
        public void submitItem(ItemStack stack, ItemDisplayContext displayContext) {
            submitItem(stack, displayContext, this.light, OverlayTexture.NO_OVERLAY);
        }

        public void submitItem(ItemStack stack, ItemDisplayContext displayContext, int lightCoords, int overlayCoords) {
            ItemStackRenderState itemRenderState = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(itemRenderState, stack, displayContext, this.slotContext.entity());
            itemRenderState.submit(this.matrixStack, this.collector, lightCoords, overlayCoords, this.renderState.outlineColor);
        }

        /**
         * 在当前姿态下提交方块模型，光照取当前帧的打包光照，覆盖层为NO_OVERLAY。
         */
        public void submitBlock(BlockState blockState) {
            submitBlock(blockState, this.light, OverlayTexture.NO_OVERLAY);
        }

        public void submitBlock(BlockState blockState, int lightCoords, int overlayCoords) {
            BlockModelRenderState blockRenderState = new BlockModelRenderState();
            Minecraft.getInstance().getBlockModelResolver().update(blockRenderState, blockState, BLOCK_DISPLAY_CONTEXT);
            blockRenderState.submitMultiLayer(this.matrixStack, this.collector, lightCoords, overlayCoords, this.renderState.outlineColor);
        }
    }
}
