package atonkish.reinfchest.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import atonkish.reinfcore.screen.ReinforcedStorageScreenHandler;
import atonkish.reinfcore.util.ReinforcingMaterial;

public class ReinforcedChestBlockEntity extends ChestBlockEntity {
  private final ContainerOpenersCounter stateManager;
  private final ReinforcingMaterial cachedMaterial;

  public ReinforcedChestBlockEntity(
      ReinforcingMaterial material, BlockPos blockPos, BlockState blockState) {
    super(ModBlockEntityType.REINFORCED_CHEST_MAP.get(material), blockPos, blockState);
    this.setItems(NonNullList.withSize(material.getSize(), ItemStack.EMPTY));
    this.stateManager =
        new ContainerOpenersCounter() {
          @Override
          protected void onOpen(Level world, BlockPos pos, BlockState state) {
            ReinforcedChestBlockEntity.playSound(world, pos, state, SoundEvents.CHEST_OPEN);
          }

          @Override
          protected void onClose(Level world, BlockPos pos, BlockState state) {
            ReinforcedChestBlockEntity.playSound(world, pos, state, SoundEvents.CHEST_CLOSE);
          }

          @Override
          protected void openerCountChanged(
              Level world, BlockPos pos, BlockState state, int oldViewerCount, int newViewerCount) {
            ReinforcedChestBlockEntity.this.signalOpenCount(
                world, pos, state, oldViewerCount, newViewerCount);
          }

          @Override
          public boolean isOwnContainer(Player player) {
            if (player.containerMenu instanceof ReinforcedStorageScreenHandler) {
              Container inventory =
                  ((ReinforcedStorageScreenHandler) player.containerMenu).getInventory();
              return inventory == ReinforcedChestBlockEntity.this
                  || inventory instanceof CompoundContainer
                      && ((CompoundContainer) inventory).contains(ReinforcedChestBlockEntity.this);
            }
            return false;
          }
        };
    this.cachedMaterial = material;
  }

  @Override
  public int getContainerSize() {
    return this.cachedMaterial.getSize();
  }

  @Override
  protected Component getDefaultName() {
    String namespace = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType()).getNamespace();
    return Component.translatable(
        "container." + namespace + "." + this.cachedMaterial.getName() + "Chest");
  }

  static void playSound(Level world, BlockPos pos, BlockState state, SoundEvent soundEvent) {
    ChestType chestType = (ChestType) state.getValue(ChestBlock.TYPE);
    if (chestType != ChestType.LEFT) {
      double d = (double) pos.getX() + 0.5D;
      double e = (double) pos.getY() + 0.5D;
      double f = (double) pos.getZ() + 0.5D;
      if (chestType == ChestType.RIGHT) {
        Direction direction = ChestBlock.getConnectedDirection(state);
        d += (double) direction.getStepX() * 0.5D;
        f += (double) direction.getStepZ() * 0.5D;
      }

      world.playSound(
          (Player) null,
          d,
          e,
          f,
          soundEvent,
          SoundSource.BLOCKS,
          0.5F,
          world.getRandom().nextFloat() * 0.1F + 0.9F);
    }
  }

  @Override
  public void startOpen(ContainerUser user) {
    if (!this.remove && !user.getLivingEntity().isSpectator()) {
      this.stateManager.incrementOpeners(
          user.getLivingEntity(),
          this.getLevel(),
          this.getBlockPos(),
          this.getBlockState(),
          user.getContainerInteractionRange());
    }
  }

  @Override
  public void stopOpen(ContainerUser user) {
    if (!this.remove && !user.getLivingEntity().isSpectator()) {
      this.stateManager.decrementOpeners(
          user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState());
    }
  }

  @Override
  protected AbstractContainerMenu createMenu(int syncId, Inventory playerInventory) {
    return ReinforcedStorageScreenHandler.createSingleBlockScreen(
        this.cachedMaterial, syncId, playerInventory, this);
  }

  @Override
  public void recheckOpen() {
    if (!this.remove) {
      this.stateManager.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
    }
  }

  public ReinforcingMaterial getMaterial() {
    return this.cachedMaterial;
  }
}
