package com.blizzard.item;

import com.blizzard.config.ConfigHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Хранилище термозащиты в NBT предметов.
 *
 * Значение пишется в корневой тег предмета (рядом с ench/display),
 * поэтому не конфликтует с зачарованиями и пользовательским именем.
 * Защита хранится как float 0.0 .. 1.0.
 */
public final class ThermoPlateData {

    /** Ключ NBT: доля защиты от холода (0.0 .. 1.0). */
    public static final String NBT_PROTECTION = "BlizzardThermoProtection";

    private ThermoPlateData() {}

    /**
     * Защита, которую даёт предмет.
     * Для термочайного пакета без NBT берётся значение его уровня из конфига.
     *
     * @param stack предмет (пакет, броня или любой другой).
     * @return 0.0 .. 1.0.
     */
    public static float getProtection(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0f;

        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey(NBT_PROTECTION)) {
            return clamp01(tag.getFloat(NBT_PROTECTION));
        }

        if (stack.getItem() instanceof ItemThermoTeaPack) {
            return (float) ConfigHandler.thermoplate.getLevelProtection(stack.getMetadata());
        }
        return 0f;
    }

    /**
     * Записывает защиту в NBT предмета (создаёт тег при необходимости).
     *
     * @param stack предмет.
     * @param value защита 0.0 .. 1.0 (значения вне диапазона обрезаются).
     */
    public static void setProtection(ItemStack stack, float value) {
        if (stack == null || stack.isEmpty()) return;

        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setFloat(NBT_PROTECTION, clamp01(value));
    }

    /**
     * Суммарная термозащита надетой брони.
     *
     * @param player игрок.
     * @return 0.0 .. 1.0.
     */
    public static float getWornProtection(EntityPlayer player) {
        if (player == null) return 0f;

        float total = 0f;
        total += pieceProtection(player, EntityEquipmentSlot.HEAD);
        total += pieceProtection(player, EntityEquipmentSlot.CHEST);
        total += pieceProtection(player, EntityEquipmentSlot.LEGS);
        total += pieceProtection(player, EntityEquipmentSlot.FEET);
        return clamp01(total);
    }

    private static float pieceProtection(EntityPlayer player, EntityEquipmentSlot slot) {
        ItemStack stack = player.getItemStackFromSlot(slot);
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemArmor)) return 0f;
        return getProtection(stack);
    }

    private static float clamp01(float value) {
        if (value < 0f) return 0f;
        if (value > 1f) return 1f;
        return value;
    }
}