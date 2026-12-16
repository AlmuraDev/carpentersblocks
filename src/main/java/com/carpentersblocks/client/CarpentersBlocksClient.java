package com.carpentersblocks.client;

import com.carpentersblocks.CarpentersBlocks;
import com.carpentersblocks.block.ICoverableBlock;
import com.carpentersblocks.client.model.CoverTints;
import com.carpentersblocks.client.model.CoverableItemModel;
import com.carpentersblocks.client.model.CoverableModel;
import com.carpentersblocks.client.renderer.CarpentersTileRenderer;
import com.carpentersblocks.registry.CbBlocks;
import com.carpentersblocks.registry.CbEntities;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import com.carpentersblocks.item.ItemBlockCarpentersSlope;
import com.carpentersblocks.network.SlopeSelectPayload;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.carpentersblocks.entity.EntityCarpentersTile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * The client side: block models and tints. Nothing outside this package refers to client classes, so the dedicated
 * server never loads them.
 */
@Mod(value = CarpentersBlocks.MOD_ID, dist = Dist.CLIENT)
public final class CarpentersBlocksClient {

    public CarpentersBlocksClient(IEventBus modBus) {
        modBus.addListener(CarpentersBlocksClient::registerClient);
        modBus.addListener(CarpentersBlocksClient::registerTints);
        NeoForge.EVENT_BUS.addListener(CarpentersBlocksClient::onMouseScroll);
    }

    /**
     * Sneak and scroll with a slope in hand switches the slope it places (1.12.2's EventHandler.onMouseEvent).
     */
    private static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.isShiftKeyDown() || !(player.getMainHandItem().getItem() instanceof ItemBlockCarpentersSlope)) {
            return;
        }
        if (event.getScrollDeltaY() != 0) {
            ClientPacketDistributor.sendToServer(new SlopeSelectPayload(player.getInventory().getSelectedSlot(), event.getScrollDeltaY() > 0));
        }
        event.setCanceled(true);
    }

    /**
     * Model types and entity renderers are client registries on 26.4, filled in a {@link RegisterEvent}.
     */
    private static void registerClient(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            if (CbEntities.CARPENTERS_TILE != null) {
                helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(CbEntities.CARPENTERS_TILE.get()),
                    (EntityRendererProvider<EntityCarpentersTile>) CarpentersTileRenderer::new);
            }
        });
        event.register(ClientRegistries.ITEM_MODEL_TYPE, helper -> helper.register(CoverableItemModel.TYPE, CoverableItemModel.Unbaked.CODEC));
        event.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, helper -> helper.register(CoverableModel.TYPE, CoverableModel.Unbaked.CODEC));
    }

    private static void registerTints(RegisterColorHandlersEvent.BlockTintSources event) {
        Block[] blocks = CbBlocks.REGISTER.getEntries().stream()
            .map(DeferredHolder::get)
            .filter(block -> block instanceof ICoverableBlock)
            .toArray(Block[]::new);
        event.register(CoverTints.createTintSources(), blocks);
    }

}
