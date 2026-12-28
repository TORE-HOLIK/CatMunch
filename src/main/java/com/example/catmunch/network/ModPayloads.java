package com.example.catmunch.network;

import com.example.catmunch.client.ClientPayloadHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPayloads {
    public static void register(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                StartMunchPayload.TYPE,
                StartMunchPayload.STREAM_CODEC,
                ClientPayloadHandler::handleStartMunch
        );
    }
}
