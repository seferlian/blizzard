package com.blizzard.compat;

import com.blizzard.Main;
import com.blizzard.command.CommandWeatherExtended;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Мост к командной карте Bukkit для гибридных ядер (CatServer, Mohist и т.п.).
 *
 * Зачем он нужен.
 * На гибридных ядрах команда, зарегистрированная Forge'ом (FMLServerStartingEvent),
 * не получает /weather: ядро держит два реестра команд, и в легаси-карте
 * (SimpleCommandMap) под именем "weather" лежит VanillaCommandWrapper с ВАНИЛЬНЫМ
 * CommandWeather, завёрнутым ещё при enablePlugins(POSTWORLD) — то есть до того,
 * как Forge зарегистрирует мод-команду. Легаси-карта опрашивается первой
 * (CraftServer.dispatchCommand), а ModCustomCommand из craftCommandMap не может
 * перехватить уже занятый label: SimpleCommandMap.register игнорирует повторную
 * регистрацию того же имени. В итоге /weather исполняет ванильный класс.
 *
 * Что делает этот класс.
 *  1) Основная стратегия: находит объект команды "weather" в легаси-карте,
 *     убирает старые записи "weather"/"minecraft:weather" и регистрирует
 *     VanillaCommandWrapper, оборачивающий CommandWeatherExtended. Тогда работают
 *     и execute, и getTabCompletions (подсказки подкоманд), и права
 *     "minecraft.command.weather".
 *  2) Запасная стратегия (если класса обёртки или его конструктора нет в форке ядра):
 *     просто удаляет записи "weather"/"minecraft:weather" из легаси-карты, чтобы
 *     диспетчеризация провалилась в craftCommandMap → ModCustomCommand →
 *     NMS-карта → CommandWeatherExtended (команда, зарегистрированная Forge'ом).
 *
 * Классы Bukkit берутся только через рефлексию: на этапе компиляции мод от Bukkit
 * не зависит, а на чистом Forge метод просто ничего не делает.
 */
public final class BukkitWeatherBridge {

    /** Класс-точка входа Bukkit API. */
    private static final String CLS_BUKKIT = "org.bukkit.Bukkit";
    /** Обёртка NMS-команды в Bukkit-команду (CraftBukkit / CatServer / Mohist). */
    private static final String CLS_VANILLA_WRAPPER = "org.bukkit.craftbukkit.command.VanillaCommandWrapper";

    /** Имя команды. */
    private static final String COMMAND_NAME = "weather";
    /** Префиксная запись в knownCommands, которую делает SimpleCommandMap. */
    private static final String COMMAND_PREFIXED = "minecraft:weather";
    /** Строка использования для обёртки. */
    private static final String USAGE = "/weather <clear|rain|thunder|blizzard|status> [duration]";

    /** Флаг: мост уже успешно установлен (повторные вызовы ничего не делают). */
    private static boolean installed = false;

    private BukkitWeatherBridge() {}

    /**
     * Устанавливает перехват /weather в командной карте Bukkit.
     * Идемпотентен: повторный вызов после успешной установки ничего не делает.
     * На чистом Forge (Bukkit отсутствует) возвращает false и ничего не логирует.
     *
     * @return true, если команда в Bukkit-карте указывает на мод либо легаси-записей
     *         нет и диспетчеризация и так идёт в NMS-карту;
     *         false — мост установить не удалось (будет повторная попытка позже).
     */
    public static synchronized boolean install() {
        if (installed) return true;

        try {
            Class<?> bukkit;
            try {
                bukkit = Class.forName(CLS_BUKKIT);
            } catch (ClassNotFoundException noBukkit) {
                // Чистый Forge — Bukkit-карты нет, работать не с чем.
                return false;
            }

            Object server = bukkit.getMethod("getServer").invoke(null);
            if (server == null) return false;

            Object commandMap = server.getClass().getMethod("getCommandMap").invoke(server);
            if (commandMap == null) return false;

            // Уже перехвачено (например, повторный вызов из FMLServerStartedEvent)?
            if (isOurCommand(getCommand(commandMap, COMMAND_NAME))) {
                installed = true;
                Main.LOGGER.info("[Blizzard] Bukkit command map already routes /weather to CommandWeatherExtended.");
                return true;
            }

            if (tryRegisterWrapper(commandMap)) {
                installed = true;
                return true;
            }

            if (tryRemoveLegacyEntries(commandMap)) {
                installed = true;
                Main.LOGGER.info("[Blizzard] Bukkit /weather rebound: strategy=remove-legacy-entry"
                        + " (dispatch goes through craftCommandMap/NMS command map).");
                return true;
            }

            Main.LOGGER.warn("[Blizzard] Bukkit /weather bridge: no strategy succeeded (commandMap={}).",
                    commandMap.getClass().getName());
            return false;
        } catch (Throwable t) {
            Main.LOGGER.warn("[Blizzard] Bukkit /weather bridge failed", t);
            return false;
        }
    }

    /**
     * Основная стратегия: зарегистрировать в легаси-карте VanillaCommandWrapper
     * вокруг CommandWeatherExtended.
     *
     * @param commandMap объект SimpleCommandMap (легаси-карта CraftServer);
     * @return true, если после регистрации "weather" указывает на нашу команду.
     */
    private static boolean tryRegisterWrapper(Object commandMap) {
        Object wrapper;
        try {
            Class<?> wrapperCls = Class.forName(CLS_VANILLA_WRAPPER);
            Constructor<?> ctor = wrapperCls.getConstructor(CommandBase.class, String.class);
            wrapper = ctor.newInstance(new CommandWeatherExtended(), USAGE);
        } catch (Throwable t) {
            Main.LOGGER.warn("[Blizzard] VanillaCommandWrapper is unavailable ({}),"
                    + " falling back to legacy-map cleanup.", String.valueOf(t));
            return false;
        }

        Map<String, Object> known = knownCommands(commandMap);
        if (known == null) return false;

        // Снимаем старые записи: SimpleCommandMap.register отказывает, если label уже занят
        // (conflict.getLabel().equals(label)). Запоминаем, чтобы вернуть при неудаче.
        Object removedDefault = known.remove(COMMAND_NAME);
        Object removedPrefixed = known.remove(COMMAND_PREFIXED);

        boolean registered = false;
        try {
            Method register = findRegisterMethod(commandMap.getClass());
            if (register != null) {
                register.invoke(commandMap, "minecraft", wrapper);
                registered = true;
            }
        } catch (Throwable t) {
            Main.LOGGER.warn("[Blizzard] Bukkit command registration failed: {}", String.valueOf(t));
        }

        if (registered && isOurCommand(getCommand(commandMap, COMMAND_NAME))) {
            Main.LOGGER.info("[Blizzard] Bukkit /weather rebound: strategy=VanillaCommandWrapper(CommandWeatherExtended).");
            return true;
        }

        // Не получилось — возвращаем карту как было, чтобы не остаться без /weather вообще.
        if (removedDefault != null) known.put(COMMAND_NAME, removedDefault);
        if (removedPrefixed != null) known.put(COMMAND_PREFIXED, removedPrefixed);
        return false;
    }

    /**
     * Запасная стратегия: убрать "weather"/"minecraft:weather" из легаси-карты.
     * Диспетчеризация уйдёт вторым шагом — в craftCommandMap (ModCustomCommand)
     * и далее в NMS-карту, где Forge уже зарегистрировал CommandWeatherExtended.
     *
     * @param commandMap объект SimpleCommandMap;
     * @return true, если записей в легаси-карте больше нет.
     */
    private static boolean tryRemoveLegacyEntries(Object commandMap) {
        Map<String, Object> known = knownCommands(commandMap);
        if (known == null) return false;
        known.remove(COMMAND_NAME);
        known.remove(COMMAND_PREFIXED);
        return getCommand(commandMap, COMMAND_NAME) == null;
    }

    // ==================== Рефлексия ====================

    /** @return объект Bukkit-команды по имени либо null. */
    private static Object getCommand(Object commandMap, String name) {
        try {
            Method m = commandMap.getClass().getMethod("getCommand", String.class);
            return m.invoke(commandMap, name);
        } catch (Throwable t) {
            return null;
        }
    }

    /** @return карта knownCommands легаси-карты либо null. */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> knownCommands(Object commandMap) {
        Field f = findField(commandMap.getClass(), "knownCommands");
        if (f == null) return null;
        try {
            f.setAccessible(true);
            Object v = f.get(commandMap);
            return v instanceof Map ? (Map<String, Object>) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** @return метод register(String, Command) командной карты либо null. */
    private static Method findRegisterMethod(Class<?> mapClass) {
        for (Method m : mapClass.getMethods()) {
            if (!m.getName().equals("register")) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == String.class) return m;
        }
        return null;
    }

    /**
     * Указывает ли Bukkit-команда на CommandWeatherExtended: либо это она сама,
     * либо внутри (VanillaCommandWrapper) лежит поле типа ICommand/CommandBase
     * со ссылкой на нашу команду.
     */
    private static boolean isOurCommand(Object bukkitCommand) {
        if (bukkitCommand == null) return false;
        if (bukkitCommand instanceof CommandWeatherExtended) return true;
        Field f = findICommandField(bukkitCommand.getClass());
        if (f == null) return false;
        try {
            f.setAccessible(true);
            return f.get(bukkitCommand) instanceof CommandWeatherExtended;
        } catch (Throwable t) {
            return false;
        }
    }

    /** @return первое нестатическое поле типа ICommand в классе и его суперклассах. */
    private static Field findICommandField(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.isSynthetic() || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (ICommand.class.isAssignableFrom(f.getType())) return f;
            }
        }
        return null;
    }

    /** Ищет поле по имени в классе и его суперклассах. */
    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // ищем выше по иерархии
            }
        }
        return null;
    }
}
