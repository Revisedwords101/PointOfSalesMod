package com.reverentworlds.revsposmod.client;

import com.reverentworlds.revsposmod.client.model.VendingMachineModel;
import com.reverentworlds.revsposmod.client.renderer.VendingMachineRenderer;
import com.reverentworlds.revsposmod.entity.ModBlockEntities;
import com.reverentworlds.revsposmod.menu.ModMenuTypes;
import com.reverentworlds.revsposmod.screen.VendingMachineScreenCustomer;
import com.reverentworlds.revsposmod.screen.VendingMachineScreenOwner;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "revsposmod", value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VendingMachineModel.LAYER_LOCATION, VendingMachineModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.VENDING_MACHINE.get(), VendingMachineRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.VENDING_MACHINE_MENU.get(), VendingMachineScreenOwner::new);
        event.register(ModMenuTypes.VENDING_MACHINE_CUSTOMER_MENU.get(), VendingMachineScreenCustomer::new);
    }
}