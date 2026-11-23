package atonkish.reinfchest.api;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.Identifier;
import atonkish.reinfchest.client.render.ModTexturedRenderLayers;
import atonkish.reinfcore.util.ReinforcingMaterial;

@Environment(EnvType.CLIENT)
public class ReinforcedChestsClientRegistry {
  @Deprecated
  public static Identifier registerMaterialAtlasTexture(
      String namespace, ReinforcingMaterial material) {
    return Sheets.CHEST_SHEET;
  }

  @Deprecated
  public static RenderType registerMaterialRenderLayer(
      String namespace, ReinforcingMaterial material) {
    return Sheets.chestSheet();
  }

  public static Material registerMaterialSingleSprite(
      String namespace, ReinforcingMaterial material) {
    return ModTexturedRenderLayers.registerMaterialSingleSprite(namespace, material);
  }

  public static Material registerMaterialLeftSprite(
      String namespace, ReinforcingMaterial material) {
    return ModTexturedRenderLayers.registerMaterialLeftSprite(namespace, material);
  }

  public static Material registerMaterialRightSprite(
      String namespace, ReinforcingMaterial material) {
    return ModTexturedRenderLayers.registerMaterialRightSprite(namespace, material);
  }
}
