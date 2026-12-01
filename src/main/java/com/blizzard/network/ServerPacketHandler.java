package com.blizzard.network;

import com.blizzard.network.client.PacketBlizzard;
import com.blizzard.network.client.VisualSyncPacket;

/**
 * Серверная заглушка IBlizzardClientHandler.
 *
 * Пакеты, зарегистрированные с Side.CLIENT, на выделенном сервере
 * никогда не обрабатываются, поэтому методы пустые. Класс существует
 * только для того, чтобы @SidedProxy в Main мог подставить реализацию
 * по имени, не создавая статических ссылок на клиентские классы
 * из общего кода.
 */
public class ServerPacketHandler implements IBlizzardClientHandler {

    @Override
    public void handleBlizzard(PacketBlizzard message) {
        // На сервере клиентские пакеты не обрабатываются.
    }

    @Override
    public void handleCold(float cold) {
        // На сервере клиентские пакеты не обрабатываются.
    }

    @Override
    public void handleVisual(VisualSyncPacket message) {
        // На сервере клиентские пакеты не обрабатываются.
    }
}
