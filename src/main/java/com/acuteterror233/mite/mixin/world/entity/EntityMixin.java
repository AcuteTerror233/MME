package com.acuteterror233.mite.mixin.world.entity;

import com.acuteterror233.mite.interfaces.BurningDeathDrop;
import com.acuteterror233.mite.world.effect.curse.CurseCap;
import com.acuteterror233.mite.world.effect.curse.CurseLogic;
import com.acuteterror233.mite.world.effect.curse.CurseState;
import com.acuteterror233.mite.world.effect.curse.MMECurses;
import com.acuteterror233.mite.world.entity.ItemBurnRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin for {@code Entity} — caps the air supply of CANNOT_HOLD_BREATH carriers at
 * {@link CurseLogic#BREATH_CAP_FRACTION} of the normal maximum. Runs on both sides so the
 * drowning prediction stays consistent with the server.
 *
 * <p>The vanilla constructor calls this virtual method to define the air entity-data default,
 * long before the {@code LivingEntity} effect storage exists — so the check reads the duck
 * {@link CurseState} (null while constructing) instead of {@code hasEffect}.</p>
 *
 * <p>It also sets dropped items alight when the entity that dropped them died in fire, which is the
 * only place every death drop passes through: loot-table rolls, equipment and custom drops all end
 * in {@code spawnAtLocation}.</p>
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    /**
     * Spawns the items a burning mob drops already on fire.
     *
     * <p>Hooked on the terminal {@code spawnAtLocation} overload — the two shorter overloads delegate
     * into it — so a single injection covers loot-table rolls, equipment and every custom drop,
     * without touching any of the individual drop paths.</p>
     *
     * <p>Fire-immune stacks (netherite scrap and friends) are skipped: they would render flames but
     * never take fire damage, which reads as a bug. The flag itself is only ever set for mobs, so a
     * player's inventory is never ignited.</p>
     *
     * @param level  the server level the item is spawned in
     * @param stack  the dropped stack
     * @param offset the spawn offset
     * @param cir    the spawned item entity
     */
    @Inject(
            method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("RETURN"))
    private void mme$igniteBurningDeathDrops(ServerLevel level, ItemStack stack, Vec3 offset,
                                             CallbackInfoReturnable<ItemEntity> cir) {
        ItemEntity item = cir.getReturnValue();
        if (item == null || item.fireImmune()) {
            return;
        }
        if ((Object) this instanceof BurningDeathDrop drop && drop.MME$DiedBurning()) {
            item.setRemainingFireTicks(ItemBurnRules.BURNING_DROP_FIRE_TICKS);
        }
    }

    /** Caps the maximum air supply for players carrying the breath curse. */
    @Inject(method = "getMaxAirSupply", at = @At("TAIL"), cancellable = true)
    private void mme$cappedBreath(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof Player player) {
            CurseState state = ((CurseCap) player).mme$curseState();
            if (state != null && state.hasCurse(MMECurses.CANNOT_HOLD_BREATH)) {
                cir.setReturnValue(Math.max(1, (int) (cir.getReturnValue() * CurseLogic.BREATH_CAP_FRACTION)));
            }
        }
    }
}
