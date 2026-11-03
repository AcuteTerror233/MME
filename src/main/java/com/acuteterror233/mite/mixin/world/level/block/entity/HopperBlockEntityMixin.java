package com.acuteterror233.mite.mixin.world.level.block.entity;

import com.acuteterror233.mite.interfaces.ItemBurnState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Mixin for {@code HopperBlockEntity}: keeps hoppers away from items that are inside MME's burn
 * fuse.
 *
 * <p>Hoppers never consult {@code pickupDelay} — the field is not referenced anywhere in the class —
 * so {@code setNeverPickUp()} does not stop them. Without this hook a hopper next to a burning pile
 * would simply suck it out of the fire and defeat the whole mechanic.</p>
 */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    /**
     * Drops burning piles from the list the hopper searches.
     *
     * <p>The list comes straight from {@code Level.getEntitiesOfClass}, which returns a fresh
     * mutable list, so removing in place is safe. Also covers the minecart-with-hopper path, since
     * both funnel through {@code getItemsAtAndAbove}.</p>
     *
     * @param level   the level
     * @param hopper  the hopper searching for items
     * @param cir     the entity list
     */
    @Inject(method = "getItemsAtAndAbove", at = @At("RETURN"))
    private static void mme$skipBurningItems(Level level, Hopper hopper,
                                             CallbackInfoReturnable<List<ItemEntity>> cir) {
        List<ItemEntity> items = cir.getReturnValue();
        if (items.isEmpty()) {
            return;
        }
        items.removeIf(item -> ((ItemBurnState) item).MME$IsBurning());
    }
}
