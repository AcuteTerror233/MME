package com.acuteterror233.mite.mixin.client.gui.screen.ingame;

import com.acuteterror233.mite.interfaces.TimedCraftingMenuExtension;
import com.acuteterror233.mite.inventory.slot.TimedCraftingResultSlot;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mixin for {@code SlotWidget}: appends MME's "not allowed to craft" warning to the item tooltip.
 *
 * <p>26.4 moved container tooltips out of {@code AbstractContainerScreen#getTooltipFromContainerItem}
 * and into each slot widget's tooltip supplier, so the old two screen-level overrides no longer had a
 * method to override. The supplier's item branch still funnels through {@code Screen.getTooltipFromItem},
 * which is where the warning is added now; the slot being hovered is available as the enclosing
 * lambda's argument, so the check stays exactly as strict as before.</p>
 *
 * <p>This targets a compiler-generated lambda method. If a future Minecraft version reorders or
 * renames it, the mixin fails loudly at startup instead of silently dropping the warning.</p>
 */
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

    /**
     * Appends the warning when the hovered slot is the timed-crafting result slot and the menu is
     * currently rejecting the craft.
     *
     * @param minecraft         the client instance passed to the tooltip call
     * @param stack             the item being described
     * @param supplierMinecraft the client instance the slot widget belongs to (unused)
     * @param slot              the slot this widget renders
     * @return the tooltip lines, with the warning appended when it applies
     */
    @Redirect(
            method = "lambda$defaultTooltipSupplier$0(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/client/gui/components/Tooltip;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;getTooltipFromItem(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private static List<Component> mme$appendCraftingWarning(Minecraft minecraft, ItemStack stack,
                                                             Minecraft supplierMinecraft, Slot slot) {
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
