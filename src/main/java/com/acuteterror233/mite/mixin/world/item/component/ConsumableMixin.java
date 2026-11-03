package com.acuteterror233.mite.mixin.world.item.component;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin for {@code Consumable} — lets a player keep eating while the hidden saturation buffer has
 * room, even though the visible food bar is already full.
 *
 * <p>Vanilla gates every food item on {@code Player#canEat}, which only asks
 * {@code FoodData#needsFood} (food level below the maximum). The saturation buffer that protects
 * the food bar is therefore impossible to refill once the bar is full, so a player who has just
 * eaten down to zero saturation cannot top it up before a fight. This hook adds that second
 * condition: a food that grants saturation at all stays edible while
 * {@code saturationLevel < foodLevel}, which is exactly the ceiling {@code FoodData#add} clamps
 * the buffer to. Foods without saturation keep the vanilla rule, since eating them would only
 * waste the item.</p>
 *
 * <p>{@code Consumable#canConsume} is the only caller of {@code Player#canEat}, and it is the only
 * place where both the eater and the food stack are available, so the check lives here rather than
 * in {@code Player}.</p>
 */
@Mixin(Consumable.class)
public abstract class ConsumableMixin {

    /**
     * Re-allows consumption when the vanilla gate refused it but the saturation buffer is not
     * full yet.
     *
     * <p>Reaching this hook with a {@code false} result means the eater is a player whose food
     * level is at its maximum (creative and {@code canAlwaysEat} foods return {@code true} before
     * the gate). Non-player eaters and foods without saturation are left untouched.</p>
     *
     * @param entity the entity trying to consume the stack
     * @param stack  the stack being consumed
     * @param cir    return callback; set to true when the saturation buffer has room
     */
    @Inject(method = "canConsume", at = @At("RETURN"), cancellable = true)
    private void mme$allowSaturationTopUp(LivingEntity entity, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            return;
        }
        if (!(entity instanceof Player player)) {
            return;
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null || food.saturation() <= 0.0F) {
            return;
        }
        FoodData foodData = player.getFoodData();
        if (foodData.getSaturationLevel() < (float) foodData.getFoodLevel()) {
            cir.setReturnValue(true);
        }
    }
}
