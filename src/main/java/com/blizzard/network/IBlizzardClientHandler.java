package com.blizzard.network;

import com.blizzard.network.client.PacketBlizzard;
import com.blizzard.network.client.VisualSyncPacket;

/**
 * Фасад клиентской обработки сетевых пакетов мода.
 *
 * Интерфейс намеренно не содержит ссылок на net.minecraft.client.*,
 * поэтому его можно хранить в общих классах (BlizzardManager) и
 * использовать из зарегистрированных на сервере IMessageHandler'ов.
 *
 * Реализация (BlizzardClientPacketHandler) создаётся только на клиенте
 * в Main.init(), поэтому на выделенном сервере клиентские классы
 * не загружаются и FML SideTransformer не выбрасывает
 * "Attempted to load class ... for invalid side SERVER".
 */
public interface IBlizzardClientHandler {

    /**
     * Обработка состояния метели (PacketBlizzard).
     *
     * @param message входящий пакет.
     */
    void handleBlizzard(PacketBlizzard message);

    /**
     * Обработка накопленного холода (ClientPacketHandlerCold.Packet).
     *
     * @param cold значение холода (0.0 – 1.0).
     */
    void handleCold(float cold);

    /**
     * Обработка визуальных настроек, присланных сервером (VisualSyncPacket).
     *
     * @param message входящий пакет.
     */
    void handleVisual(VisualSyncPacket message);
}
