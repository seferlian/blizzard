package com.blizzard.registry;

import com.blizzard.item.ItemThermoTeaPack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Реестр предметов мода Blizzard.
 */
public final class BlizzardItems {

    /** Термочайный пакет (термопластина) — 5 уровней защиты. */
    public static final ItemThermoTeaPack THERMO_TEA_PACK = new ItemThermoTeaPack();

    private BlizzardItems() {}

    /** Регистрация предметов — вызывать из Main.preInit(). */
    public static void register() {
        ForgeRegistries.ITEMS.register(THERMO_TEA_PACK);
    }
}