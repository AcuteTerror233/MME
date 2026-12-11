package com.acuteterror233.mite.mixin.client.gui.screen.ingame;

import com.acuteterror233.mite.interfaces.TimedCraftingMenuExtension;
import com.acuteterror233.mite.inventory.slot.TimedCraftingResultSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Mixin for {@code SlotWidget.TooltipProvider.WithDefaultFilledSlot}: appends MME's "not allowed to
 * craft" warning to the item tooltip.
 *
 * <p>26.4 moved container tooltips out of {@code AbstractContainerScreen#getTooltipFromContainerItem}
 * and into a per-slot {@code TooltipProvider} strategy. The default provider returned by
 * {@code SlotWidget#defaultTooltip} is {@code WithDefaultFilledSlot}, whose {@code forFilledSlot}
 * funnels the item branch through {@code Screen.getTooltipFromItem}. Hooking that call keeps the
 * warning on every default slot tooltip, and the slot being hovered is a parameter of
 * {@code forFilledSlot}, so the check stays exactly as strict as before.</p>
 *
 * <p>Targeting {@code forFilledSlot} rather than a compiler-generated lambda is deliberate: 26.4
 * replaced the old {@code lambda$defaultTooltipSupplier$0} with this named method, and a lambda name
 * is not a stable anchor across versions.</p>
 */
@Mixin(SlotWidget.TooltipProvider.WithDefaultFilledSlot.class)
public abstract class SlotWidgetMixin {

    /**
     * Appends the warning when the hovered slot is the timed-crafting result slot and the menu is
     * currently rejecting the craft.
     *
     * @param minecraft the client instance passed to the tooltip call
     * @param stack     the item being described
     * @param slot      the slot this widget renders
     * @param slotStack the item of the slot being described (same instance as {@code stack})
     * @return the tooltip lines, with the warning appended when it applies
     */
    @Redirect(
            method = "forFilledSlot(Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;getTooltipFromItem(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private List<Component> mme$appendCraftingWarning(Minecraft minecraft, ItemStack stack, Slot slot,
                                                      ItemStack slotStack) {
        List<Component> lines = Screen.getTooltipFromItem(minecraft, stack);
        if (slot instanceof TimedCraftingResultSlot
                && minecraft.player != null
                && minecraft.player.containerMenu instanceof TimedCraftingMenuExtension extension
                && !extension.MME$IsAllowCrafting()) {
            lines.add(Component.translatable("mme.craftingTable.noAllowedCrafting"));
        }
        return lines;
    }
}
