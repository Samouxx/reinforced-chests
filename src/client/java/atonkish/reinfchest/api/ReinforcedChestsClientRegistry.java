package atonkish.reinfchest.api;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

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
    // 26.x no longer has Sheets.chestSheet(): this is what it returned
    return RenderTypes.entityCutout(Sheets.CHEST_SHEET);
  }

  public static SpriteId registerMaterialSingleSprite(
      String namespace, ReinforcingMaterial material) {
    return ModTexturedRenderLayers.registerMaterialSingleSprite(namespace, material);
  }

  public static SpriteId registerMaterialLeftSprite(
      String namespace, ReinforcingMaterial material) {
    return ModTexturedRenderLayers.registerMaterialLeftSprite(namespace, material);
  }

  public static SpriteId registerMaterialRightSprite(
      String namespace, ReinforcingMaterial material) {
    return ModTexturedRenderLayers.registerMaterialRightSprite(namespace, material);
  }
}
