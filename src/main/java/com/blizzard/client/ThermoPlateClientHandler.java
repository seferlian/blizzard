package com.blizzard.client;

import com.blizzard.Tags;
import com.blizzard.item.ItemThermoTeaPack;
import com.blizzard.item.ThermoPlateData;
import com.blizzard.registry.BlizzardItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Locale;

/**
 * Клиентская часть термочайного пакета: модель и подсказка с процентом защиты.
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = Tags.MODID, value = Side.CLIENT)
public final class ThermoPlateClientHandler {

    private ThermoPlateClientHandler() {}

    @SubscribeEvent
    public static void onModelRegistry(ModelRegistryEvent event) {
        ModelResourceLocation model = new ModelResourceLocation(
                BlizzardItems.THERMO_TEA_PACK.getRegistryName(), "inventory");

        for (int meta = 0; meta < ItemThermoTeaPack.TIERS; meta++) {
            ModelLoader.setCustomModelResourceLocation(BlizzardItems.THERMO_TEA_PACK, meta, model);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ItemArmor)
                && !(stack.getItem() instanceof ItemThermoTeaPack)) return;

        float protection = ThermoPlateData.getProtection(stack);
        if (protection <= 0f) return;

        event.getToolTip().add(TextFormatting.AQUA
                + I18n.format("tooltip.blizzard.thermo_protection", formatPercent(protection)));
    }

    private static String formatPercent(float protection) {
        float percent = protection * 100f;
        if (Math.abs(percent - Math.round(percent)) < 0.05f) {
            return Math.round(percent) + "%";
        }
        return String.format(Locale.ROOT, "%.1f%%", percent);
    }
}