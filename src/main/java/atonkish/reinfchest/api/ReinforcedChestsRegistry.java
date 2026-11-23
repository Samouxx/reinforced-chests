package atonkish.reinfchest.api;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import atonkish.reinfchest.block.ModBlocks;
import atonkish.reinfchest.block.entity.ModBlockEntityType;
import atonkish.reinfchest.block.entity.ReinforcedChestBlockEntity;
import atonkish.reinfchest.item.ModItems;
import atonkish.reinfchest.stat.ModStats;
import atonkish.reinfcore.util.ReinforcingMaterial;

public class ReinforcedChestsRegistry {
  public static Identifier registerMaterialOpenStat(
      String namespace, ReinforcingMaterial material) {
    return ModStats.registerMaterialOpen(namespace, material);
  }

  public static Block registerMaterialBlock(
      String namespace, ReinforcingMaterial material, BlockBehaviour.Properties settings) {
    return ModBlocks.registerMaterial(namespace, material, settings);
  }

  public static BlockEntityType<ReinforcedChestBlockEntity> registerMaterialBlockEntityType(
      String namespace, ReinforcingMaterial material) {
    return ModBlockEntityType.registerMaterial(namespace, material);
  }

  public static Item registerMaterialItem(
      String namespace, ReinforcingMaterial material, Item.Properties settings) {
    return ModItems.registerMaterial(material, settings);
  }

  public static void registerMaterialItemGroupIcon(String namespace, ReinforcingMaterial material) {
    ModItems.registerMaterialItemGroupIcon(material);
  }
}
