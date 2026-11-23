package atonkish.reinfchest.client.render;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.ChestType;
import atonkish.reinfcore.util.ReinforcingMaterial;

@Environment(EnvType.CLIENT)
public class ModTexturedRenderLayers {
  public static final Map<ReinforcingMaterial, Material> REINFORCED_CHEST_SINGLE_MAP =
      new LinkedHashMap<>();
  public static final Map<ReinforcingMaterial, Material> REINFORCED_CHEST_LEFT_MAP =
      new LinkedHashMap<>();
  public static final Map<ReinforcingMaterial, Material> REINFORCED_CHEST_RIGHT_MAP =
      new LinkedHashMap<>();

  public static Material registerMaterialSingleSprite(
      String namespace, ReinforcingMaterial material) {
    if (!REINFORCED_CHEST_SINGLE_MAP.containsKey(material)) {
      Material identifier =
          getReinforcedChestTextureSpriteIdentifier(namespace, material, "single");
      REINFORCED_CHEST_SINGLE_MAP.put(material, identifier);
    }

    return REINFORCED_CHEST_SINGLE_MAP.get(material);
  }

  public static Material registerMaterialLeftSprite(
      String namespace, ReinforcingMaterial material) {
    if (!REINFORCED_CHEST_LEFT_MAP.containsKey(material)) {
      Material identifier =
          getReinforcedChestTextureSpriteIdentifier(namespace, material, "left");
      REINFORCED_CHEST_LEFT_MAP.put(material, identifier);
    }

    return REINFORCED_CHEST_LEFT_MAP.get(material);
  }

  public static Material registerMaterialRightSprite(
      String namespace, ReinforcingMaterial material) {
    if (!REINFORCED_CHEST_RIGHT_MAP.containsKey(material)) {
      Material identifier =
          getReinforcedChestTextureSpriteIdentifier(namespace, material, "right");
      REINFORCED_CHEST_RIGHT_MAP.put(material, identifier);
    }

    return REINFORCED_CHEST_RIGHT_MAP.get(material);
  }

  private static Material getReinforcedChestTextureSpriteIdentifier(
      String namespace, ReinforcingMaterial material, String variant) {
    Identifier textureId =
        Identifier.fromNamespaceAndPath(namespace, String.format("entity/chest/%s/%s", material.getName(), variant));
    return new Material(Sheets.CHEST_SHEET, textureId);
  }

  public static Material getReinforcedChestTextureId(
      ReinforcingMaterial material, ChestRenderState.ChestMaterialType variant, ChestType type) {
    switch (variant) {
      case ChestRenderState.ChestMaterialType.CHRISTMAS:
        return getReinforcedChestTextureId(
            type,
            Sheets.CHEST_XMAS_LOCATION,
            Sheets.CHEST_XMAS_LOCATION_LEFT,
            Sheets.CHEST_XMAS_LOCATION_RIGHT);
      default:
        return getReinforcedChestTextureId(
            type,
            REINFORCED_CHEST_SINGLE_MAP.get(material),
            REINFORCED_CHEST_LEFT_MAP.get(material),
            REINFORCED_CHEST_RIGHT_MAP.get(material));
    }
  }

  private static Material getReinforcedChestTextureId(
      ChestType type, Material single, Material left, Material right) {
    switch (type) {
      case LEFT:
        return left;
      case RIGHT:
        return right;
      case SINGLE:
      default:
        return single;
    }
  }
}
