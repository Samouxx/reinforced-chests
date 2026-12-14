package atonkish.reinfchest;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

import atonkish.reinfchest.api.ReinforcedChestsClientModInitializer;
import atonkish.reinfchest.api.ReinforcedChestsClientRegistry;
import atonkish.reinfchest.block.entity.ModBlockEntityType;
import atonkish.reinfchest.block.entity.ReinforcedChestBlockEntity;
import atonkish.reinfchest.client.render.block.entity.ReinforcedChestBlockEntityRenderer;
import atonkish.reinfchest.util.ReinforcingMaterialSettings;
import atonkish.reinfcore.api.ReinforcedCoreClientModInitializer;
import atonkish.reinfcore.api.ReinforcedCoreClientRegistry;
import atonkish.reinfcore.util.ReinforcingMaterial;

@Environment(EnvType.CLIENT)
public class ReinforcedChestsClientMod implements ReinforcedCoreClientModInitializer {
  @Override
  public void onInitializeReinforcedCoreClient() {
    // init Reinforced Core
    initializeReinforcedCoreClient();

    // init Reinforced Chests
    initializeReinforcedChestsClient();

    // entrypoint: "reinfchest-client"
    FabricLoader.getInstance()
        .getEntrypoints(
            String.format("%s-client", ReinforcedChestsMod.MOD_ID),
            ReinforcedChestsClientModInitializer.class)
        .forEach(ReinforcedChestsClientModInitializer::onInitializeReinforcedChestsClient);
  }

  private static void initializeReinforcedCoreClient() {
    for (ReinforcingMaterialSettings materialSettings : ReinforcingMaterialSettings.values()) {
      ReinforcingMaterial material = materialSettings.getMaterial();

      // Reinforced Storage Screen
      ReinforcedCoreClientRegistry.registerMaterialSingleBlockScreen(material);
      ReinforcedCoreClientRegistry.registerMaterialDoubleBlockScreen(material);
    }
  }

  private static void initializeReinforcedChestsClient() {
    for (ReinforcingMaterialSettings materialSettings : ReinforcingMaterialSettings.values()) {
      ReinforcingMaterial material = materialSettings.getMaterial();

      // Textured Render Layers
      ReinforcedChestsClientRegistry.registerMaterialSingleSprite(
          ReinforcedChestsMod.MOD_ID, material);
      ReinforcedChestsClientRegistry.registerMaterialLeftSprite(
          ReinforcedChestsMod.MOD_ID, material);
      ReinforcedChestsClientRegistry.registerMaterialRightSprite(
          ReinforcedChestsMod.MOD_ID, material);

      // Block Entity Renderer: 26.4 replaced BlockEntityRenderers.register with a client registry,
      // keyed by the block entity type's id. Anonymous class, not a method reference: the registry
      // refuses the same object twice.
      BlockEntityType<ReinforcedChestBlockEntity> type =
          ModBlockEntityType.REINFORCED_CHEST_MAP.get(material);
      BlockEntityRendererProvider<
              ReinforcedChestBlockEntity,
              ReinforcedChestBlockEntityRenderer.ReinforcedChestRenderState>
          provider =
              new BlockEntityRendererProvider<>() {
                @Override
                public ReinforcedChestBlockEntityRenderer create(
                    BlockEntityRendererProvider.Context context) {
                  return new ReinforcedChestBlockEntityRenderer(context);
                }
              };
      Registry.register(
          BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
          BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
          provider);
    }
  }
}
