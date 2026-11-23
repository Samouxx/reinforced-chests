package atonkish.reinfchest.block;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import atonkish.reinfchest.block.entity.ReinforcedChestBlockEntity;
import atonkish.reinfchest.stat.ModStats;
import atonkish.reinfcore.screen.ReinforcedStorageScreenHandler;
import atonkish.reinfcore.util.ReinforcingMaterial;

public class ReinforcedChestBlock extends ChestBlock {
  private static final Map<
          ReinforcingMaterial,
          DoubleBlockCombiner.Combiner<
              ChestBlockEntity, Optional<MenuProvider>>>
      NAME_RETRIEVER_MAP = new LinkedHashMap<>();
  private final ReinforcingMaterial material;

  protected ReinforcedChestBlock(
      ReinforcingMaterial material,
      SoundEvent openSound,
      SoundEvent closeSound,
      Supplier<BlockEntityType<? extends ChestBlockEntity>> supplier,
      BlockBehaviour.Properties settings) {
    super(supplier, openSound, closeSound, settings);
    this.material = material;

    registerMaterialNameRetriever(material);
  }

  protected static DoubleBlockCombiner.Combiner<
          ChestBlockEntity, Optional<MenuProvider>>
      registerMaterialNameRetriever(ReinforcingMaterial material) {
    if (!NAME_RETRIEVER_MAP.containsKey(material)) {
      DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<MenuProvider>>
          nameRetriever =
              new DoubleBlockCombiner.Combiner<
                  ChestBlockEntity, Optional<MenuProvider>>() {
                public Optional<MenuProvider> acceptDouble(
                    ChestBlockEntity chestBlockEntity, ChestBlockEntity chestBlockEntity2) {
                  final Container inventory =
                      new CompoundContainer(chestBlockEntity, chestBlockEntity2);
                  return Optional.of(
                      new MenuProvider() {
                        @Nullable public AbstractContainerMenu createMenu(
                            int i, Inventory playerInventory, Player playerEntity) {
                          if (chestBlockEntity.canOpen(playerEntity)
                              && chestBlockEntity2.canOpen(playerEntity)) {
                            chestBlockEntity.unpackLootTable(playerInventory.player);
                            chestBlockEntity2.unpackLootTable(playerInventory.player);
                            return ReinforcedStorageScreenHandler.createDoubleBlockScreen(
                                material, i, playerInventory, inventory);
                          } else {
                            return null;
                          }
                        }

                        public Component getDisplayName() {
                          if (chestBlockEntity.hasCustomName()) {
                            return chestBlockEntity.getDisplayName();
                          } else {
                            String namespace =
                                BlockEntityType.getKey(chestBlockEntity.getType()).getNamespace();
                            return (Component)
                                (chestBlockEntity2.hasCustomName()
                                    ? chestBlockEntity2.getDisplayName()
                                    : Component.translatable(
                                        "container."
                                            + namespace
                                            + "."
                                            + material.getName()
                                            + "ChestDouble"));
                          }
                        }
                      });
                }

                public Optional<MenuProvider> acceptSingle(
                    ChestBlockEntity chestBlockEntity) {
                  return Optional.of(chestBlockEntity);
                }

                public Optional<MenuProvider> acceptNone() {
                  return Optional.empty();
                }
              };
      NAME_RETRIEVER_MAP.put(material, nameRetriever);
    }

    return NAME_RETRIEVER_MAP.get(material);
  }

  @Override
  protected Stat<Identifier> getOpenChestStat() {
    return Stats.CUSTOM.get(ModStats.OPEN_REINFORCED_CHEST_MAP.get(this.material));
  }

  @Override
  @Nullable public MenuProvider getMenuProvider(
      BlockState state, Level world, BlockPos pos) {
    return ((Optional<MenuProvider>)
            this.combine(state, world, pos, false)
                .apply(NAME_RETRIEVER_MAP.get(this.material)))
        .orElse((MenuProvider) null);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ReinforcedChestBlockEntity(this.material, pos, state);
  }

  public ReinforcingMaterial getMaterial() {
    return this.material;
  }
}
