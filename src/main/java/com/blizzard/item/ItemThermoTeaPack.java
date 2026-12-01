package com.blizzard.item;

import com.blizzard.Tags;
import com.blizzard.config.ConfigHandler;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * «Термочайный пакет» — термопластина, вставляемая в броню на наковальне.
 *
 * Метаданные 0..4 — уровни I..V (значения защиты задаются в конфиге).
 * Точное значение защиты хранится в NBT (см. ThermoPlateData),
 * что позволяет администратору выдать пакет с произвольным процентом.
 */
public class ItemThermoTeaPack extends Item {

    /** Количество уровней (метаданных) предмета. */
    public static final int TIERS = 5;

    public ItemThermoTeaPack() {
        setRegistryName(Tags.MODID, "thermo_tea_pack");
        setTranslationKey(Tags.MODID + ".thermo_tea_pack");
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(16);
        setCreativeTab(CreativeTabs.MISC);
    }

    /**
     * Название зависит от уровня: item.blizzard.thermo_tea_pack.<meta>.name
     */
    @Override
    public String getTranslationKey(ItemStack stack) {
        int level = clampInt(stack.getMetadata(), 0, TIERS - 1);
        return super.getTranslationKey(stack) + "." + level;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;

        int levels = Math.max(1, ConfigHandler.thermoplate.getLevelsCount());
        for (int level = 0; level < levels; level++) {
            items.add(new ItemStack(this, 1, level));
        }
    }

    /**
     * Создаёт пакет с точным значением защиты (для команды администратора).
     *
     * @param protection защита 0.0 .. 1.0.
     * @return готовый стек с NBT.
     */
    public ItemStack createStack(float protection) {
        int level = ConfigHandler.thermoplate.getNearestLevel(protection);
        ItemStack stack = new ItemStack(this, 1, level);
        ThermoPlateData.setProtection(stack, protection);
        return stack;
    }

    private static int clampInt(int value, int min, int max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}