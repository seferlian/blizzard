package com.blizzard.handler;

import com.blizzard.Tags;
import com.blizzard.config.ConfigHandler;
import com.blizzard.item.ThermoPlateData;
import com.blizzard.registry.BlizzardItems;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Наковальня: броня + термочайный пакет -> броня с NBT-защитой от холода.
 *
 * Пластина только усиливает защиту: если у брони уже есть большее значение,
 * результат не создаётся (предметы и опыт не тратятся).
 */
@Mod.EventBusSubscriber(modid = Tags.MODID)
public final class ThermoPlateAnvilHandler {

    private ThermoPlateAnvilHandler() {}

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) return;
        if (!(left.getItem() instanceof ItemArmor)) return;
        if (right.getItem() != BlizzardItems.THERMO_TEA_PACK) return;

        float protection = ThermoPlateData.getProtection(right);
        if (protection <= 0f) return;
        if (protection <= ThermoPlateData.getProtection(left)) return;

        ItemStack output = left.copy();
        output.setCount(1);
        ThermoPlateData.setProtection(output, protection);

        String name = event.getName();
        if (name != null && !name.isEmpty()) {
            output.setStackDisplayName(name);
        }

        event.setOutput(output);
        event.setCost(Math.max(1, ConfigHandler.thermoplate.anvilCost));
        event.setMaterialCost(1);
    }
}