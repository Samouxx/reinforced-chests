package atonkish.reinfchest.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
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
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import org.jetbrains.annotations.Nullable;

import atonkish.reinfchest.block.ReinforcedChestBlock;
import atonkish.reinfchest.client.render.ModTexturedRenderLayers;
import atonkish.reinfcore.util.ReinforcingMaterial;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

@Environment(EnvType.CLIENT)
public class ReinforcedChestBlockEntityRenderer<T extends BlockEntity & LidBlockEntity>
    implements BlockEntityRenderer<T, ChestRenderState> {
  private final MaterialSet materials;
  private final ChestModel singleChest;
  private final ChestModel doubleChestLeft;
  private final ChestModel doubleChestRight;
  private final boolean christmas;

  public ReinforcedChestBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    this.materials = context.materials();
    this.christmas = ChestRenderer.xmasTextures();
    this.singleChest = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
    this.doubleChestLeft =
        new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT));
    this.doubleChestRight =
        new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT));
  }

  public ChestRenderState createRenderState() {
    return new ChestRenderState();
  }

  @Override
  public void extractRenderState(
      T blockEntity,
      ChestRenderState chestBlockEntityRenderState,
      float f,
      Vec3 vec3d,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlayCommand) {
    BlockEntityRenderState.extractBase(
        blockEntity, chestBlockEntityRenderState, crumblingOverlayCommand);
    boolean bl = blockEntity.getLevel() != null;
    BlockState blockState =
        bl
            ? blockEntity.getBlockState()
            : (BlockState) Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
    chestBlockEntityRenderState.type =
        blockState.hasProperty(ChestBlock.TYPE)
            ? (ChestType) blockState.getValue(ChestBlock.TYPE)
            : ChestType.SINGLE;
    chestBlockEntityRenderState.angle =
        ((Direction) blockState.getValue(ChestBlock.FACING)).toYRot();
    chestBlockEntityRenderState.material = this.getVariant(blockEntity, this.christmas);
    DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> propertySource;
    if (bl && blockState.getBlock() instanceof ReinforcedChestBlock chestBlock) {
      propertySource =
          chestBlock.combine(
              blockState, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
    } else {
      propertySource = DoubleBlockCombiner.Combiner::acceptNone;
    }

    chestBlockEntityRenderState.open =
        ((Float2FloatFunction)
                propertySource.apply(
                    ChestBlock.opennessCombiner((LidBlockEntity) blockEntity)))
            .get(f);
    if (chestBlockEntityRenderState.type != ChestType.SINGLE) {
      chestBlockEntityRenderState.lightCoords =
          ((Int2IntFunction) propertySource.apply(new BrightnessCombiner<>()))
              .applyAsInt(chestBlockEntityRenderState.lightCoords);
    }
  }

  public void submit(
      ChestRenderState chestBlockEntityRenderState,
      PoseStack matrixStack,
      SubmitNodeCollector orderedRenderCommandQueue,
      CameraRenderState cameraRenderState) {
    matrixStack.pushPose();
    matrixStack.translate(0.5F, 0.5F, 0.5F);
    matrixStack.mulPose(Axis.YP.rotationDegrees(-chestBlockEntityRenderState.angle));
    matrixStack.translate(-0.5F, -0.5F, -0.5F);
    float f = chestBlockEntityRenderState.open;
    f = 1.0F - f;
    f = 1.0F - f * f * f;
    ReinforcingMaterial material =
        ((ReinforcedChestBlock) chestBlockEntityRenderState.blockState.getBlock()).getMaterial();
    Material spriteIdentifier =
        ModTexturedRenderLayers.getReinforcedChestTextureId(
            material, chestBlockEntityRenderState.material, chestBlockEntityRenderState.type);
    RenderType renderLayer = spriteIdentifier.renderType(RenderTypes::entityCutout);
    TextureAtlasSprite sprite = this.materials.get(spriteIdentifier);
    if (chestBlockEntityRenderState.type != ChestType.SINGLE) {
      if (chestBlockEntityRenderState.type == ChestType.LEFT) {
        orderedRenderCommandQueue.submitModel(
            this.doubleChestLeft,
            f,
            matrixStack,
            renderLayer,
            chestBlockEntityRenderState.lightCoords,
            OverlayTexture.NO_OVERLAY,
            -1,
            sprite,
            0,
            chestBlockEntityRenderState.breakProgress);
      } else {
        orderedRenderCommandQueue.submitModel(
            this.doubleChestRight,
            f,
            matrixStack,
            renderLayer,
            chestBlockEntityRenderState.lightCoords,
            OverlayTexture.NO_OVERLAY,
            -1,
            sprite,
            0,
            chestBlockEntityRenderState.breakProgress);
      }
    } else {
      orderedRenderCommandQueue.submitModel(
          this.singleChest,
          f,
          matrixStack,
          renderLayer,
          chestBlockEntityRenderState.lightCoords,
          OverlayTexture.NO_OVERLAY,
          -1,
          sprite,
          0,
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
