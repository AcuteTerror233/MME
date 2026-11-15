package com.acuteterror233.mite.mixin.client.renderer;

import com.acuteterror233.mite.MMEClient;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for {@code EntityRenderers}: adds MME's mob renderers to the client renderer registry.
 *
 * <p>26.4 turned entity renderers into a registry filled by {@code EntityRenderers.bootstrap}, and
 * made the old {@code register} helper private; Fabric's {@code EntityRendererRegistry} has been
 * removed in the matching API version. Injecting at the head of {@code bootstrap} therefore runs at
 * the same moment as the old registration calls and uses the very registry vanilla is filling, which
 * keeps the original behaviour (one renderer per MME entity type) intact.</p>
 */
@Mixin(EntityRenderers.class)
public abstract class EntityRenderersMixin {

    /**
     * Registers MME's renderers before vanilla fills the registry.
     *
     * @param registry the client entity renderer registry
     * @param ci       callback (unused; {@code bootstrap} returns void in 26.4 snapshot 8)
     */
    @Inject(method = "bootstrap", at = @At("HEAD"))
    private static void mme$registerMobRenderers(WritableRegistry<EntityRendererProvider<?>> registry,
                                                 CallbackInfo ci) {
        MMEClient.registerRenderers(registry);
    }
}
