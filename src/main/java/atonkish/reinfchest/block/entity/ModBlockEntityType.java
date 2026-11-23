package atonkish.reinfchest.block.entity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

import atonkish.reinfchest.block.ModBlocks;
import atonkish.reinfcore.util.ReinforcingMaterial;

public class ModBlockEntityType {
  public static final Map<ReinforcingMaterial, BlockEntityType<ReinforcedChestBlockEntity>>
      REINFORCED_CHEST_MAP = new LinkedHashMap<>();

  public static BlockEntityType<ReinforcedChestBlockEntity> registerMaterial(
      String namespace, ReinforcingMaterial material) {
    if (!REINFORCED_CHEST_MAP.containsKey(material)) {
      String id = material.getName() + "_chest";
      Block block = ModBlocks.REINFORCED_CHEST_MAP.get(material);
      // 26.x moved the vanilla register helper to BlockEntityTypes, with a ResourceKey: the type is
      // now registered directly, as that helper does (its constructor is public)
      BlockEntityType<ReinforcedChestBlockEntity> blockEntityType =
          Registry.register(
              BuiltInRegistries.BLOCK_ENTITY_TYPE,
              Identifier.fromNamespaceAndPath(namespace, id),
              new BlockEntityType<>(
                  (blockPos, blockState) ->
                      new ReinforcedChestBlockEntity(material, blockPos, blockState),
                  Set.of(block)));
      REINFORCED_CHEST_MAP.put(material, blockEntityType);

      // The vanilla set of chest blocks is immutable in 26.x: Fabric API's addValidBlock extends it
      BlockEntityTypes.CHEST.addValidBlock(block);
    }

    return REINFORCED_CHEST_MAP.get(material);
  }
}
