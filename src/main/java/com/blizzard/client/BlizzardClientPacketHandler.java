package com.blizzard.client;

import com.blizzard.config.ClientVisualConfig;
import com.blizzard.network.IBlizzardClientHandler;
import com.blizzard.network.client.PacketBlizzard;
import com.blizzard.network.client.VisualSyncPacket;
import com.blizzard.raycast.BlizzardClientExposure;
import com.blizzard.weather.BlizzardReflection;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Клиентская реализация IBlizzardClientHandler.
 *
 * Здесь и только здесь живут обращения к net.minecraft.client.*
 * (Minecraft, mc.world типа WorldClient). Экземпляр создаётся
 * исключительно на клиенте (см. Main.init), поэтому на выделенном
 * сервере этот класс не загружается.
 *
 * Каждый пакет применяется в главном потоке клиента через addScheduledTask:
 * мир нельзя менять из сетевого потока.
 */
@SideOnly(Side.CLIENT)
public class BlizzardClientPacketHandler implements IBlizzardClientHandler {

    /**
     * Применяет состояние метели к клиентскому миру и передаёт exposure
     * в клиентский калькулятор.
     *
     * @param message входящий пакет.
     */
    @Override
    public void handleBlizzard(PacketBlizzard message) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            Minecraft mc = Minecraft.getMinecraft();
            // Проверяем, что мир уже загружен (пакет мог прийти до входа в мир)
            if (mc.world != null) {
                // Устанавливаем флаг активности и остаток времени
                BlizzardReflection.setBlizzard(mc.world, message.active, message.duration);
                // Устанавливаем визуальную силу для шейдера и снежинок
                BlizzardReflection.setBlizzardStrength(mc.world, message.strength);
                // Передаём exposure в клиентский калькулятор (интерполяция + EMA)
                BlizzardClientExposure.onPacket(message.skyExposure, message.openness);
            }
        });
    }

    /**
     * Передаёт значение холода в клиентскую интерполяцию.
     *
     * @param cold значение холода (0.0 – 1.0).
     */
    @Override
    public void handleCold(float cold) {
        Minecraft.getMinecraft().addScheduledTask(() ->
                BlizzardClientCold.onPacket(cold)
        );
    }

    /**
     * Применяет визуальные настройки сервера к клиентскому конфигу.
     * После этого ClientVisualConfig.serverSynced = true, и геттеры
     * возвращают значения сервера вместо локального blizzard.cfg.
     *
     * @param message входящий пакет.
     */
    @Override
    public void handleVisual(VisualSyncPacket message) {
        Minecraft.getMinecraft().addScheduledTask(() ->
                ClientVisualConfig.apply(message)
        );
    }

    /**
     * Сброс клиентского состояния при выходе с сервера или из мира.
     *
     * Без сброса значения, полученные от предыдущего сервера, остаются:
     * ClientVisualConfig продолжает игнорировать локальный blizzard.cfg,
     * а HUD холода может показать остаточное значение в мире без мода.
     *
     * Событие приходит из сетевого потока, поэтому переключаемся
     * на главный поток клиента.
     *
     * @param event событие отключения.
     */
    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            ClientVisualConfig.reset();
            BlizzardClientExposure.reset();
            BlizzardClientCold.reset();
        });
    }
}
