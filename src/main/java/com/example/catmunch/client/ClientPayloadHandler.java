package com.example.catmunch.client;

import com.example.catmunch.network.StartMunchPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientPayloadHandler {
    public static void handleStartMunch(final StartMunchPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> ClientMunchTracker.startMunch(
                payload.entityId(),
                payload.durationTicks(),
                payload.feederId()
        ));
    }
}
