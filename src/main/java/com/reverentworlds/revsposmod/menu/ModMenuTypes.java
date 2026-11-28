package com.reverentworlds.revsposmod.menu; // adjust package if needed

import com.reverentworlds.revsposmod.RevsPOSMod;
import com.reverentworlds.revsposmod.screen.VendingMachineScreenHandlerCustomer;
import com.reverentworlds.revsposmod.screen.VendingMachineScreenHandlerOwner;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, RevsPOSMod.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<VendingMachineScreenHandlerOwner>> VENDING_MACHINE_MENU =
            MENUS.register("vending_machine_menu", () ->
                    IMenuTypeExtension.create(VendingMachineScreenHandlerOwner::new));

    public static final DeferredHolder<MenuType<?>, MenuType<VendingMachineScreenHandlerCustomer>> VENDING_MACHINE_CUSTOMER_MENU =
            MENUS.register("vending_machine_menu_customer", () ->
                    IMenuTypeExtension.create(VendingMachineScreenHandlerCustomer::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
