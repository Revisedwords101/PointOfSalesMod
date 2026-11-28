package com.reverentworlds.revsposmod.screen;

import com.reverentworlds.revsposmod.ModBlocks;
import com.reverentworlds.revsposmod.menu.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class VendingMachineScreenHandlerCustomer extends AbstractContainerMenu {
    private final IItemHandler itemHandler;
    private final ContainerLevelAccess access;
    private final int id;
    private final Inventory playerInventory;

    // 12 shelf slots + 1 payment slot + 1 output slot = 14
    private static final int TE_INVENTORY_SLOT_COUNT = 14;
    private static final int PAYMENT_SLOT_INDEX = 12;
    private static final int OUTPUT_SLOT_INDEX = 13;
    private static final int PLAYER_INVENTORY_START = TE_INVENTORY_SLOT_COUNT;
    private static final int PLAYER_INVENTORY_END = PLAYER_INVENTORY_START + 36;

    public VendingMachineScreenHandlerCustomer(int id, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(id, playerInventory, new ItemStackHandler(23), ContainerLevelAccess.NULL);
    }

    public VendingMachineScreenHandlerCustomer(int id, Inventory playerInventory, IItemHandler itemHandler, ContainerLevelAccess access) {
        super(ModMenuTypes.VENDING_MACHINE_CUSTOMER_MENU.get(), id);
        this.itemHandler = itemHandler;
        this.id = id;
        this.playerInventory = playerInventory;
        this.access = access;

        // 3x4 Vending Machine Shelf Slots
        int shelfStartX = 306; // Top-left X of the item slot
        int shelfStartY = 61;  // Top-left Y of the item slot
        int shelfStepX = 27;   // Horizontal pixel distance from slots
        int shelfStepY = 34;   // Vertical pixel distance from shelves

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 3; col++) {
                int index = col + row * 3;
                this.addSlot(new SlotItemHandler(
                        itemHandler,
                        index,
                        shelfStartX + col * shelfStepX,
                        shelfStartY + row * shelfStepY
                ) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public boolean mayPickup(Player player) {
                        return false;
                    }
                });
            }
        }

        // Payment Slot & Drop Output Slot (index 13)
        this.addSlot(new SlotItemHandler(itemHandler, PAYMENT_SLOT_INDEX, 418, 197));
        this.addSlot(new SlotItemHandler(itemHandler, OUTPUT_SLOT_INDEX, 334, 223) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Player Inventory (3x9)
        int invStartX = 40;
        int invStartY = 80;
        int invStepX = 25;     // Horizontal distance between player inventory slots
        int invStepY = 25;     // Vertical distance between player inventory rows


        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        invStartX + col * invStepX,
                        invStartY + row * invStepY
                ));
            }
        }

        // Player Hotbar (1x9)
        int hotbarY = 162;     // Top-left Y of the hotbar item icons
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(
                    playerInventory,
                    col,
                    invStartX + col * invStepX,
                    hotbarY
            ));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < PAYMENT_SLOT_INDEX) {
            return ItemStack.EMPTY;
        }

        Slot sourceSlot = this.slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (index < TE_INVENTORY_SLOT_COUNT) {
            if (!this.moveItemStackTo(sourceStack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < PLAYER_INVENTORY_END) {
            if (!this.moveItemStackTo(sourceStack, PAYMENT_SLOT_INDEX, PAYMENT_SLOT_INDEX + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }

        sourceSlot.onTake(player, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        // Automatically returns false and closes the UI if the block breaks or player walks away
        return stillValid(this.access, player, ModBlocks.VENDING_MACHINE.get());
    }
}
