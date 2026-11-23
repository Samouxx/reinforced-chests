package atonkish.reinfchest.block;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import atonkish.reinfchest.block.entity.ModBlockEntityType;
import atonkish.reinfcore.util.ReinforcingMaterial;

public class ModBlocks {
  public static final Map<ReinforcingMaterial, Block> REINFORCED_CHEST_MAP = new LinkedHashMap<>();
  public static final Map<ReinforcingMaterial, BlockBehaviour.Properties>
      REINFORCED_CHEST_SETTINGS_MAP = new LinkedHashMap<>();

  public static Block registerMaterial(
      String namespace, ReinforcingMaterial material, BlockBehaviour.Properties settings) {
    if (!REINFORCED_CHEST_SETTINGS_MAP.containsKey(material)) {
      REINFORCED_CHEST_SETTINGS_MAP.put(material, settings);
    }

    if (!REINFORCED_CHEST_MAP.containsKey(material)) {
      Block block =
          ModBlocks.register(
              Identifier.fromNamespaceAndPath(namespace, material.getName() + "_chest"),
              (abstractBlockSettings) ->
                  new ReinforcedChestBlock(
                      material,
                      SoundEvents.CHEST_OPEN,
                      SoundEvents.CHEST_CLOSE,
                      () -> ModBlockEntityType.REINFORCED_CHEST_MAP.get(material),
                      abstractBlockSettings),
              REINFORCED_CHEST_SETTINGS_MAP.get(material));
      REINFORCED_CHEST_MAP.put(material, block);
    }

    return REINFORCED_CHEST_MAP.get(material);
  }

  private static Block register(
      ResourceKey<Block> key,
      Function<BlockBehaviour.Properties, Block> factory,
      BlockBehaviour.Properties settings) {
    Block block = factory.apply(settings.setId(key));
    return Registry.register(BuiltInRegistries.BLOCK, key, block);
  }

  private static Block register(
      Identifier id,
      Function<BlockBehaviour.Properties, Block> factory,
      BlockBehaviour.Properties settings) {
    return register(keyOf(id), factory, settings);
  }

  private static ResourceKey<Block> keyOf(Identifier id) {
    return ResourceKey.create(Registries.BLOCK, id);
  }
}
