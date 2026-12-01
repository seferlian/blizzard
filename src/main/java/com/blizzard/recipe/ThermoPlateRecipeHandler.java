package com.blizzard.recipe;

import com.blizzard.Main;
import com.blizzard.Tags;
import com.blizzard.config.ConfigHandler;
import com.blizzard.registry.BlizzardItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Регистрирует рецепты термочайного пакета по данным из конфига.
 *
 * Рецепты собираются при загрузке мира (RegistryEvent.Register<IRecipe>),
 * поэтому изменения в конфиге применяются после перезапуска игры,
 * а не по команде /blizzard reload.
 */
@Mod.EventBusSubscriber(modid = Tags.MODID)
public final class ThermoPlateRecipeHandler {

    private ThermoPlateRecipeHandler() {}

    @SubscribeEvent
    public static void onRegisterRecipes(RegistryEvent.Register<IRecipe> event) {
        ConfigHandler.Thermoplate config = ConfigHandler.thermoplate;
        int levels = config.getLevelsCount();

        for (int level = 0; level < levels; level++) {
            if (!config.isRecipeEnabled(level)) continue;

            NonNullList<Ingredient> ingredients = parseIngredients(config.getRecipeIngredients(level));
            if (ingredients == null || ingredients.isEmpty()) {
                Main.LOGGER.warn("[Blizzard] Thermoplate recipe for level {} is empty or has unknown ingredients - skipped.",
                        level + 1);
                continue;
            }

            ItemStack output = new ItemStack(BlizzardItems.THERMO_TEA_PACK,
                    config.getRecipeOutputCount(level), level);
            ShapelessRecipes recipe = new ShapelessRecipes(Tags.MODID, output, ingredients);
            recipe.setRegistryName(new ResourceLocation(Tags.MODID, "thermo_tea_pack_" + (level + 1)));
            event.getRegistry().register(recipe);

            Main.LOGGER.info("[Blizzard] Registered thermoplate recipe {} for level {}.",
                    recipe.getRegistryName(), level + 1);
        }
    }

    /**
     * Разбирает строку конфига вида "modid:name:meta,modid:name".
     *
     * @return список ингредиентов или null, если хотя бы один предмет не найден.
     */
    private static NonNullList<Ingredient> parseIngredients(String line) {
        NonNullList<Ingredient> result = NonNullList.create();
        if (line == null || line.trim().isEmpty()) return result;

        for (String raw : line.split(",")) {
            String entry = raw.trim();
            if (entry.isEmpty()) continue;

            ItemStack stack = parseStack(entry);
            if (stack == null) {
                Main.LOGGER.warn("[Blizzard] Unknown ingredient '{}' in thermoplate recipe.", entry);
                return null;
            }
            result.add(Ingredient.fromStacks(stack));
        }
        return result;
    }

    private static ItemStack parseStack(String entry) {
        String[] parts = entry.split(":");
        if (parts.length < 2 || parts.length > 3) return null;

        ResourceLocation id;
        try {
            id = new ResourceLocation(parts[0], parts[1]);
        } catch (Exception e) {
            return null;
        }

        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null) return null;

        int meta = 0;
        if (parts.length == 3) {
            try {
                meta = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if (meta < 0) return null;
        return new ItemStack(item, 1, meta);
    }
}