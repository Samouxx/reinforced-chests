package atonkish.reinfchest.gametest.testcase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import atonkish.reinfchest.ReinforcedChestsMod;
import atonkish.reinfchest.gametest.util.MockServerPlayerHelper;
import atonkish.reinfchest.gametest.util.TestIdentifier;
import atonkish.reinfchest.item.ModItems;
import atonkish.reinfcore.gametest.TestFunction;
import atonkish.reinfcore.util.ReinforcingMaterials;

public class AdvancementTests {
  private static final String TEST_ENVIRONMENT_DEFAULT =
      String.format("%s:advancement/default", ReinforcedChestsMod.MOD_ID);
  private static final String TEST_STRUCTURE_EMPTY = "fabric-gametest-api-v1:empty";

  public static final Collection<TestFunction> TEST_FUNCTIONS =
      new ArrayList<>() {
        {
          // Iron Chest
          {
            // from Modded Copper Chest (for backward compatible)
            add(
                AdvancementTests.createTest(
                    "Obtain Iron Chest recipe advancement by having Modded Copper Chest",
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("copper")),
                    Identifier.fromNamespaceAndPath(ReinforcedChestsMod.MOD_ID, "recipes/decorations/iron_chest")));
            add(
                AdvancementTests.createTest(
                    "Obtain Iron Chest recipe advancement by having Iron Ingot",
                    Items.IRON_INGOT,
                    Identifier.fromNamespaceAndPath(ReinforcedChestsMod.MOD_ID, "recipes/decorations/iron_chest")));

            // from Copper Chests
            for (Item item :
                List.of(
                    Items.COPPER_CHEST,
                    Items.EXPOSED_COPPER_CHEST,
                    Items.WEATHERED_COPPER_CHEST,
                    Items.OXIDIZED_COPPER_CHEST,
                    Items.WAXED_COPPER_CHEST,
                    Items.WAXED_EXPOSED_COPPER_CHEST,
                    Items.WAXED_WEATHERED_COPPER_CHEST,
                    Items.WAXED_OXIDIZED_COPPER_CHEST)) {
              add(
                  AdvancementTests.createTest(
                      String.format(
                          "Obtain Iron Chest from %s recipe advancement by having %s",
                          item.getName().getString(), item.getName().getString()),
                      item,
                      Identifier.fromNamespaceAndPath(
                          ReinforcedChestsMod.MOD_ID,
                          "recipes/decorations/iron_chest_from_copper_chests")));
            }
            add(
                AdvancementTests.createTest(
                    "Obtain Iron Chest from Copper Chests recipe advancement by having Iron Ingot",
                    Items.IRON_INGOT,
                    Identifier.fromNamespaceAndPath(
                        ReinforcedChestsMod.MOD_ID,
                        "recipes/decorations/iron_chest_from_copper_chests")));
          }

          // Gold Chest
          add(
              AdvancementTests.createTest(
                  "Obtain Gold Chest recipe advancement by having Iron Chest",
                  ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("iron")),
                  Identifier.fromNamespaceAndPath(ReinforcedChestsMod.MOD_ID, "recipes/decorations/gold_chest")));
          add(
              AdvancementTests.createTest(
                  "Obtain Gold Chest recipe advancement by having Gold Ingot",
                  Items.GOLD_INGOT,
                  Identifier.fromNamespaceAndPath(ReinforcedChestsMod.MOD_ID, "recipes/decorations/gold_chest")));

          // Diamond Chest
          add(
              AdvancementTests.createTest(
                  "Obtain Diamond Chest recipe advancement by having Gold Chest",
                  ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("gold")),
                  Identifier.fromNamespaceAndPath(ReinforcedChestsMod.MOD_ID, "recipes/decorations/diamond_chest")));
          add(
              AdvancementTests.createTest(
                  "Obtain Diamond Chest recipe advancement by having Diamond",
                  Items.DIAMOND,
                  Identifier.fromNamespaceAndPath(ReinforcedChestsMod.MOD_ID, "recipes/decorations/diamond_chest")));

          // Netherite Chest
          add(
              AdvancementTests.createTest(
                  "Obtain Netherite Chest recipe advancement by having Diamond Chest",
                  ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("diamond")),
                  Identifier.fromNamespaceAndPath(
                      ReinforcedChestsMod.MOD_ID, "recipes/decorations/netherite_chest_smithing")));
          add(
              AdvancementTests.createTest(
                  "Obtain Netherite Chest recipe advancement by having Netherite Ingot",
                  Items.NETHERITE_INGOT,
                  Identifier.fromNamespaceAndPath(
                      ReinforcedChestsMod.MOD_ID, "recipes/decorations/netherite_chest_smithing")));
        }
      };

  private static TestFunction createTest(String name, Item item, Identifier advancementId) {
    Identifier testIdentifier =
        TestIdentifier.of(ReinforcedChestsMod.MOD_ID, AdvancementTests.class, name);

    return new TestFunction(
        testIdentifier,
        AdvancementTests.TEST_ENVIRONMENT_DEFAULT,
        AdvancementTests.TEST_STRUCTURE_EMPTY,
        20,
        0,
        true,
        Rotation.NONE,
        false,
        1,
        1,
        false,
        (context) -> {
          // Arrange
          ServerPlayer player =
              MockServerPlayerHelper.spawn(context, GameType.SURVIVAL, Vec3.atLowerCornerOf(BlockPos.ZERO));
          AdvancementHolder entry =
              context.getLevel().getServer().getAdvancements().get(advancementId);
          AdvancementProgress progress = player.getAdvancements().getOrStartProgress(entry);

          // Act
          CompletableFuture<Void> futurePartialAct1 = new CompletableFuture<>();
          CompletableFuture<Void> futurePartialAct2 = new CompletableFuture<>();

          Map<String, Boolean> progressMap = new HashMap<String, Boolean>();
          String progressMapKeyBeforeHavingItem = "beforeHavingItem";
          String progressMapKeyAfterHavingItem = "afterHavingItem";

          long tickOrigin = 0;
          context.runAtTickTime(
              tickOrigin,
              () -> {
                progressMap.put(progressMapKeyBeforeHavingItem, progress.isDone());

                player.addItem(new ItemStack(item));

                futurePartialAct1.complete(null);
              });

          long tickObtained = 1;
          context.runAtTickTime(
              tickObtained,
              () -> {
                progressMap.put(progressMapKeyAfterHavingItem, progress.isDone());

                futurePartialAct2.complete(null);
              });

          // Assert
          CompletableFuture.allOf(futurePartialAct1, futurePartialAct2)
              .thenRun(
                  () -> {
                    try {
                      context.assertFalse(
                          progressMap.get(progressMapKeyBeforeHavingItem),
                          Component.nullToEmpty(
                              String.format(
                                  "Expected that advancement %s has not been done yet, but it has been already done.",
                                  entry)));
                      context.assertTrue(
                          progressMap.get(progressMapKeyAfterHavingItem),
                          Component.nullToEmpty(
                              String.format(
                                  "Expected that advancement %s has been done, but it has not been done yet.",
                                  entry)));
                    } catch (Exception e) {
                      ReinforcedChestsMod.LOGGER.error("[{}] {}", testIdentifier, e.getMessage());
                      throw e;
                    } finally {
                      MockServerPlayerHelper.destroy(context, player);
                    }

                    context.succeed();
                  });
        });
  }
}
