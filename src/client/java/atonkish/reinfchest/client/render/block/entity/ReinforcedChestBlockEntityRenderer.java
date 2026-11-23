package atonkish.reinfchest.client.render.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import org.jetbrains.annotations.Nullable;

import atonkish.reinfchest.block.ReinforcedChestBlock;
import atonkish.reinfchest.client.render.ModTexturedRenderLayers;
import atonkish.reinfcore.util.ReinforcingMaterial;

@Environment(EnvType.CLIENT)
public class ReinforcedChestBlockEntityRenderer<T extends BlockEntity & LidBlockEntity>
    implements BlockEntityRenderer<
        T, ReinforcedChestBlockEntityRenderer.ReinforcedChestRenderState> {
  /** Since 26.x, the render state hides the block: the chest material is kept here instead. */
  public static class ReinforcedChestRenderState extends ChestRenderState {
    public ReinforcingMaterial reinforcingMaterial;
  }

  private final SpriteGetter sprites;
  private final MultiblockChestResources<ChestModel> models;
  private final boolean christmas;

  public ReinforcedChestBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    // Since 26.x, like the vanilla ChestRenderer: sprites come from a SpriteGetter, and the
    // single, left and right models are built together from the vanilla chest layers
    this.sprites = context.sprites();
    this.christmas = ChestRenderer.xmasTextures();
    this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
  }

  public ReinforcedChestRenderState createRenderState() {
    return new ReinforcedChestRenderState();
  }

  @Override
  public void extractRenderState(
      T blockEntity,
      ReinforcedChestRenderState chestBlockEntityRenderState,
      float f,
      Vec3 vec3d,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlayCommand) {
    BlockEntityRenderState.extractBase(
        blockEntity, chestBlockEntityRenderState, crumblingOverlayCommand);
    boolean bl = blockEntity.getLevel() != null;
    BlockState blockState =
        bl
            ? blockEntity.getBlockState()
            : (BlockState)
                Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
    chestBlockEntityRenderState.type =
        blockState.hasProperty(ChestBlock.TYPE)
            ? (ChestType) blockState.getValue(ChestBlock.TYPE)
            : ChestType.SINGLE;
    chestBlockEntityRenderState.facing = (Direction) blockState.getValue(ChestBlock.FACING);
    chestBlockEntityRenderState.reinforcingMaterial =
        ((ReinforcedChestBlock) blockEntity.getBlockState().getBlock()).getMaterial();
    chestBlockEntityRenderState.material = this.getVariant(blockEntity, this.christmas);
    DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> propertySource;
    if (bl && blockState.getBlock() instanceof ReinforcedChestBlock chestBlock) {
      propertySource =
          chestBlock.combine(blockState, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
    } else {
      propertySource = DoubleBlockCombiner.Combiner::acceptNone;
    }

    chestBlockEntityRenderState.open =
        ((Float2FloatFunction)
                propertySource.apply(ChestBlock.opennessCombiner((LidBlockEntity) blockEntity)))
            .get(f);
    if (chestBlockEntityRenderState.type != ChestType.SINGLE) {
      chestBlockEntityRenderState.lightCoords =
          ((Int2IntFunction) propertySource.apply(new BrightnessCombiner<>()))
              .applyAsInt(chestBlockEntityRenderState.lightCoords);
    }
  }

  public void submit(
      ReinforcedChestRenderState chestBlockEntityRenderState,
      PoseStack matrixStack,
      SubmitNodeCollector orderedRenderCommandQueue,
      CameraRenderState cameraRenderState) {
    // Same steps as the vanilla 26.x ChestRenderer, with the reinforced chest textures
    matrixStack.pushPose();
    matrixStack.mulPose(ChestRenderer.modelTransformation(chestBlockEntityRenderState.facing));
    float f = chestBlockEntityRenderState.open;
    f = 1.0F - f;
    f = 1.0F - f * f * f;
    ReinforcingMaterial material = chestBlockEntityRenderState.reinforcingMaterial;
    SpriteId spriteIdentifier =
        ModTexturedRenderLayers.getReinforcedChestTextureId(
            material, chestBlockEntityRenderState.material, chestBlockEntityRenderState.type);
    ChestModel model = this.models.select(chestBlockEntityRenderState.type);
    orderedRenderCommandQueue.submitModel(
        model,
        f,
        matrixStack,
        chestBlockEntityRenderState.lightCoords,
        OverlayTexture.NO_OVERLAY,
        -1,
        spriteIdentifier,
        this.sprites,
        0);
    if (chestBlockEntityRenderState.breakProgress != null) {
      orderedRenderCommandQueue
          .order(1)
          .submitCrumblingOverlay(
              model,
              f,
              matrixStack,
              spriteIdentifier.renderType(model.renderType()),
              chestBlockEntityRenderState.lightCoords,
              OverlayTexture.NO_OVERLAY,
              -1,
              chestBlockEntityRenderState.breakProgress);
    }

    matrixStack.popPose();
  }

  private ChestRenderState.ChestMaterialType getVariant(
      BlockEntity blockEntity, boolean christmas) {
    if (christmas) {
      return ChestRenderState.ChestMaterialType.CHRISTMAS;
    } else {
      return ChestRenderState.ChestMaterialType.REGULAR;
    }
  }
}
