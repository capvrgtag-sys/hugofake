package de.hugofake;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class HugoFakeClient implements ClientModInitializer {
    private int ticks = 0;

    @Override
    public void onInitializeClient() {
        FakeConfig.reloadIfChanged();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++ticks % 20 == 0) FakeConfig.reloadIfChanged();
        });
    }
}
