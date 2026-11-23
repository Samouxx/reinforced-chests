package atonkish.reinfchest.gametest.testcase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.block.Rotation;
import atonkish.reinfchest.ReinforcedChestsMod;
import atonkish.reinfchest.gametest.util.TestIdentifier;
import atonkish.reinfchest.item.ModItems;
import atonkish.reinfcore.gametest.TestFunction;
import atonkish.reinfcore.util.ReinforcingMaterials;

public class RecipeTests {
  private static final String TEST_ENVIRONMENT_DEFAULT =
      String.format("%s:recipe/default", ReinforcedChestsMod.MOD_ID);
  private static final String TEST_STRUCTURE_EMPTY = "fabric-gametest-api-v1:empty";

  public static final Collection<TestFunction> TEST_FUNCTIONS =
      new ArrayList<>() {
        {
          // Iron Chest
          {
            {
              // from Modded Copper Chest (for backward compatible)
              ItemStack baseChest =
                  new ItemStack(
                      ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("copper")));
              ItemStack material = new ItemStack(Items.IRON_INGOT);
              ItemStack chest =
                  new ItemStack(
                      ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("iron")));

              add(
                  RecipeTests.createTest(
                      "Craft Iron Chest",
                      RecipeType.CRAFTING,
                      CraftingInput.of(
                          3,
                          3,
                          List.of(
                              material, material, material, material, baseChest, material, material,
                              material, material)),
                      chest));
            }

            {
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
                ItemStack baseChest = new ItemStack(item);
                ItemStack material = new ItemStack(Items.IRON_INGOT);
                ItemStack chest =
                    new ItemStack(
                        ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("iron")));

                add(
                    RecipeTests.createTest(
                        String.format(
                            "Craft Iron Chest from %s", baseChest.getItem().getName().getString()),
                        RecipeType.CRAFTING,
                        CraftingInput.of(
                            3,
                            3,
                            List.of(
                                material, material, material, material, baseChest, material,
                                material, material, material)),
                        chest));
              }
            }
          }

          // Gold Chest
          {
            ItemStack baseChest =
                new ItemStack(
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("iron")));
            ItemStack material = new ItemStack(Items.GOLD_INGOT);
            ItemStack chest =
                new ItemStack(
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("gold")));

            add(
                RecipeTests.createTest(
                    "Craft Gold Chest",
                    RecipeType.CRAFTING,
                    CraftingInput.of(
                        3,
                        3,
                        List.of(
                            material, material, material, material, baseChest, material, material,
                            material, material)),
                    chest));
          }

          // Diamond Chest
          {
            ItemStack baseChest =
                new ItemStack(
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("gold")));
            ItemStack material = new ItemStack(Items.DIAMOND);
            ItemStack chest =
                new ItemStack(
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("diamond")));

            add(
                RecipeTests.createTest(
                    "Craft Diamond Chest",
                    RecipeType.CRAFTING,
                    CraftingInput.of(
                        3,
                        3,
                        List.of(
                            material, material, material, material, baseChest, material, material,
                            material, material)),
                    chest));
          }

          // Netherite Chest
          {
            ItemStack template = new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
            ItemStack baseChest =
                new ItemStack(
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("diamond")));
            ItemStack material = new ItemStack(Items.NETHERITE_INGOT);
            ItemStack chest =
                new ItemStack(
                    ModItems.REINFORCED_CHEST_MAP.get(ReinforcingMaterials.MAP.get("netherite")));

            add(
                RecipeTests.createTest(
                    "Smithing Netherite Chest",
                    RecipeType.SMITHING,
                    new SmithingRecipeInput(template, baseChest, material),
                    chest));
          }
        }
      };

  private static <I extends RecipeInput, T extends Recipe<I>> TestFunction createTest(
      String name, RecipeType<T> type, I input, ItemStack expected) {
    Identifier testIdentifier =
        TestIdentifier.of(ReinforcedChestsMod.MOD_ID, RecipeTests.class, name);

    return new TestFunction(
        testIdentifier,
        RecipeTests.TEST_ENVIRONMENT_DEFAULT,
        RecipeTests.TEST_STRUCTURE_EMPTY,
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
          ServerLevel world = context.getLevel();
          RecipeManager recipeManager = world.recipeAccess();
          RegistryAccess registryManager = world.registryAccess();
          T recipe = recipeManager.getRecipeFor(type, input, world).orElseThrow().value();

          // Act
          ItemStack actual = recipe.assemble(input, registryManager);

          // Assert
          try {
            context.assertTrue(
                ItemStack.matches(actual, expected),
                Component.nullToEmpty("Recipe result differs from expected."));
          } catch (Exception e) {
            ReinforcedChestsMod.LOGGER.error("[{}] {}", testIdentifier, e.getMessage());
            throw e;
          }

          context.succeed();
        });
  }
}
