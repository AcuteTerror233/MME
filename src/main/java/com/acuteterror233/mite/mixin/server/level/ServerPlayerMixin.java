package com.acuteterror233.mite.mixin.server.level;

import com.acuteterror233.mite.world.effect.curse.CurseCap;
import com.acuteterror233.mite.world.effect.curse.CurseLogic;
import com.acuteterror233.mite.world.effect.curse.CurseState;
import com.acuteterror233.mite.world.player.ExperienceSynchronizer;
import com.acuteterror233.mite.world.player.PlayerLevelScaling;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for {@code ServerPlayer} — extends server-side player ticking with MME status sync.
 *
 * <p>An injected hook inside {@code doTick} (right before the vanilla {@code Player#tick} call)
 * pushes a {@code ClientboundSetHealthPacket} every tick so health, hunger and saturation changes
 * made by MME systems reach the client immediately, and advances the per-player
 * {@link ExperienceSynchronizer} (MME's experience rework). Everything here is server-side only —
 * {@code doTick} runs exclusively on the server player.</p>
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player {
    /** Shadowed vanilla network connection used to push packets. */
    @Shadow
    public ServerGamePacketListenerImpl connection;

    /** Per-player synchronizer for MME's custom experience handling. */
    @Unique
    private final ExperienceSynchronizer mme$experienceSynchronizer = new ExperienceSynchronizer((ServerPlayer) (Object) this);

    /** Experience level held when {@code die} started, before anything else touched it. */
    @Unique
    private int mme$levelBeforeDeath;

    public ServerPlayerMixin(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    /**
     * Injected before the vanilla tick call in {@code doTick}: synchronizes health/food/saturation
     * to the client and ticks the MME experience synchronizer.
     *
     * @param ci injection callback (unused; never cancelled)
     */
    @Inject(method = "doTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;tick()V"))
    public void doTick(CallbackInfo ci) {
        this.connection.send(new ClientboundSetHealthPacket(this.getHealth(), this.getFoodData().getFoodLevel(), this.getFoodData().getSaturationLevel()));
        this.mme$experienceSynchronizer.tick();
    }

    /** Copies every curse and the MME food-nutrition value from the dying player onto the respawned one. */
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void restoreFrom(ServerPlayer that, boolean keepEverything, CallbackInfo ci) {
        CurseState state = ((CurseCap) this).mme$curseState();
        state.copyFrom(((CurseCap) that).mme$curseState());
        for (Holder<MobEffect> curse : state.curses()) {
            if (!hasEffect(curse)) {
                addEffect(CurseLogic.hiddenInstance(curse));
            }
        }
        this.foodData.MME$SetFoodNutrition(that.getFoodData().MME$GetFoodNutrition());
    }

    /**
     * Records the level as {@code die} starts, so the decay below does not have to guess whether
     * vanilla zeroed anything in between.
     *
     * @param source the killing damage source
     * @param ci     injection callback
     */
    @Inject(method = "die", at = @At("HEAD"))
    private void mme$captureLevelOnDeath(DamageSource source, CallbackInfo ci) {
        this.mme$levelBeforeDeath = this.experienceLevel;
    }

    /**
     * Charges one level for dying while already at or below zero, down to
     * {@link PlayerLevelScaling#LEVEL_FLOOR}.
     *
     * <p>Dying with a positive level is left to vanilla: the level is kept and only the experience
     * reward drops, so debt can only ever come from dying again and again at zero. The debt is
     * mirrored into {@code totalExperience} as {@code level * NEGATIVE_LEVEL_XP} so
     * {@code ExperienceSynchronizer} stays consistent on the next tick.</p>
     *
     * @param source the killing damage source
     * @param ci     injection callback
     */
    @Inject(method = "die", at = @At("TAIL"))
    private void mme$decayLevelOnDeath(DamageSource source, CallbackInfo ci) {
        if (this.mme$levelBeforeDeath > 0) {
            return;
        }
        this.experienceLevel = Math.max(this.mme$levelBeforeDeath - 1, PlayerLevelScaling.LEVEL_FLOOR);
        this.experienceProgress = 0.0F;
        this.totalExperience = this.experienceLevel * PlayerLevelScaling.NEGATIVE_LEVEL_XP;
    }
}
