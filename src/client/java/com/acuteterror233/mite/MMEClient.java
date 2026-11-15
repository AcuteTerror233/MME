package com.acuteterror233.mite;

import com.acuteterror233.mite.hotkey.MMEAutoModes;
import com.acuteterror233.mite.hotkey.MMEKeybinds;
import com.acuteterror233.mite.interfaces.FoodDataExtension;
import com.acuteterror233.mite.network.FoodNutritionPayload;
import com.acuteterror233.mite.network.PlaceSourceLiquidPayload;
import com.acuteterror233.mite.renderer.entity.*;
import com.acuteterror233.mite.world.entity.MMEEntityTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * MME mod client entrypoint, implementing {@link ClientModInitializer}.
 * Registers the MITE-style hotkeys (zoom camera, auto harvest/use modes, place-source-liquid),
 * the client tick hook that sends place-source-liquid requests, the S2C nutrition receiver, and
 * one renderer for each of the 15 MME entity types (registered from {@code EntityRenderersMixin}
 * once vanilla bootstraps its renderer registry). Client-only; the dedicated server never
 * loads this class.
 */
public class MMEClient implements ClientModInitializer {
    /** Initializes keybinds and auto modes, wires the place-source-liquid tick hook and nutrition receiver, then registers one renderer per MME entity type. */
    @Override
    public void onInitializeClient() {
        MMEKeybinds.init();
        MMEAutoModes.init();

        // Place-source-liquid hotkey: send the placement request to the server on each key press
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (MMEKeybinds.PLACE_SOURCE_LIQUID.consumeClick()) {
                if (minecraft.player != null) {
                    ClientPlayNetworking.send(PlaceSourceLiquidPayload.INSTANCE);
                }
            }
        });

        // Nutrition sync: store the server-side protein/fiber/sugar counters on the client food data
        ClientPlayNetworking.registerGlobalReceiver(FoodNutritionPayload.TYPE, (payload, context) -> {
            LocalPlayer player = context.player();
            if (player != null) {
                ((FoodDataExtension) player.getFoodData()).MME$SetFoodNutrition(payload.nutrition());
            }
        });
    }

    /**
     * Registers MME's mob renderers.
     *
     * <p>26.4 removed {@code EntityRenderers.register} from the public surface and turned entity
     * renderers into a registry; Fabric's {@code EntityRendererRegistry} is gone as well. The mixin on
     * {@code EntityRenderers.bootstrap} hands over that registry while vanilla is still filling it, so
     * the registrations happen at exactly the same point as before.</p>
     *
     * @param registry the client entity renderer registry
     */
    public static void registerRenderers(WritableRegistry<EntityRendererProvider<?>> registry) {
        register(registry, MMEEntityTypes.GHOUL, GhoulRenderer::new);
        register(registry, MMEEntityTypes.REVENANT, RevenantRenderer::new);
        register(registry, MMEEntityTypes.ANCIENT_CORPSE, AncientCorpseRenderer::new);
        register(registry, MMEEntityTypes.SKELETON_LORD, SkeletonLordRenderer::new);
        register(registry, MMEEntityTypes.ANCIENT_SKELETON_LORD, AncientSkeletonLordRenderer::new);
        register(registry, MMEEntityTypes.SHADOW, ShadowRenderer::new);
        register(registry, MMEEntityTypes.WIGHT, WightRenderer::new);
        register(registry, MMEEntityTypes.INVISIBLE_STALKER, InvisibleStalkerRenderer::new);
        register(registry, MMEEntityTypes.DEMON_SPIDER, DemonSpiderRenderer::new);
        register(registry, MMEEntityTypes.PHASE_SPIDER, PhaseSpiderRenderer::new);
        register(registry, MMEEntityTypes.INFERNAL_CREEPER, InfernalCreeperRenderer::new);
        register(registry, MMEEntityTypes.FIRE_ELEMENTAL, FireElementalRenderer::new);
        register(registry, MMEEntityTypes.VAMPIRE_BAT, VampireBatRenderer::new);
        register(registry, MMEEntityTypes.NIGHTWING, NightwingRenderer::new);
        register(registry, MMEEntityTypes.GIANT_VAMPIRE_BAT, GiantVampireBatRenderer::new);
    }

    /**
     * Registers one renderer under the same key vanilla uses (the entity type's id).
     *
     * @param registry the client entity renderer registry
     * @param type     the entity type to render
     * @param provider the renderer factory
     * @param <E>      the entity type
     */
    private static <E extends Entity> void register(WritableRegistry<EntityRendererProvider<?>> registry,
                                                    EntityType<? extends E> type,
                                                    EntityRendererProvider<E> provider) {
        Registry.register(registry, BuiltInRegistries.ENTITY_TYPE.getKey(type),
                (EntityRendererProvider<?>) provider);
    }
}
