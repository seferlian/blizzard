package com.blizzard.compat;

import com.blizzard.Main;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Самопроверка CoreMod после старта сервера.
 *
 * Нужна, чтобы в логе было однозначно видно, применились ли ASM-патчи
 * (WorldInfo/World/CommandWeather). Особенно важно на гибридных ядрах
 * (CatServer, Mohist): там ванильный /weather вызывается в обход
 * Forge-регистрации, и если патч CommandWeather не применился, команда
 * молча работает по-ванильному. Одна строка в логе сразу показывает,
 * какой из механизмов активен.
 */
public final class BlizzardDiagnostics {

    /** Строка использования, которую возвращает пропатченный CommandWeather.getUsage. */
    private static final String EXPECTED_USAGE =
            "/weather <clear|rain|thunder|blizzard|status> [duration]";

    private BlizzardDiagnostics() {}

    /**
     * @return true, если в класс World добавлены поля метели (ASM-патч применён).
     */
    public static boolean isWorldPatched() {
        return hasField(World.class, "blizzardTime");
    }

    /**
     * @return true, если в класс WorldInfo добавлены поля метели (ASM-патч применён).
     */
    public static boolean isWorldInfoPatched() {
        return hasField(WorldInfo.class, "blizzardTime");
    }

    /**
     * @return true, если ванильный CommandWeather пропатчен (его getUsage
     *         возвращает нашу строку использования).
     */
    public static boolean isCommandWeatherPatched() {
        try {
            Class<?> cw = Class.forName("net.minecraft.command.CommandWeather");
            Object instance = cw.getDeclaredConstructor().newInstance();

            // Метод ищем по дескриптору: в dev он getUsage, в prod — func_71518_a.
            Method usage = null;
            for (Method m : cw.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1
                        && p[0].getName().equals("net.minecraft.command.ICommandSender")
                        && m.getReturnType() == String.class) {
                    usage = m;
                    break;
                }
            }
            if (usage == null) return false;

            Object result = usage.invoke(instance, new Object[] { null });
            return EXPECTED_USAGE.equals(result);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Пишет в лог отчёт о состоянии ASM-патчей. Вызывается один раз
     * на FMLServerStartedEvent.
     */
    public static void logStartupReport() {
        boolean world = isWorldPatched();
        boolean info = isWorldInfoPatched();
        boolean command = isCommandWeatherPatched();

        Main.LOGGER.info("[Blizzard] CoreMod check: World={}, WorldInfo={}, CommandWeather={}",
                world, info, command);

        if (!world || !info) {
            Main.LOGGER.error("[Blizzard] CoreMod patches are NOT applied (World={}, WorldInfo={}) —"
                            + " the mod will not work. Make sure the jar is loaded as a coremod"
                            + " (manifest FMLCorePlugin) and no other transformer strips its hooks.",
                    world, info);
        }

        if (!command) {
            Main.LOGGER.warn("[Blizzard] Vanilla CommandWeather is NOT patched:"
                    + " /weather on hybrid cores relies on the Bukkit bridge only.");
        }
    }

    /** @return true, если в классе (или его суперклассах) есть поле с указанным именем. */
    private static boolean hasField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                if (f != null) return true;
            } catch (NoSuchFieldException ignored) {
                // ищем выше по иерархии
            }
        }
        return false;
    }
}
