package com.example.catmunch.client;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientMunchTracker {
    public static class State {
        public final int totalTicks;
        public final int feederId;
        public int remainingTicks;

        public State(int durationTicks, int feederId) {
            this.totalTicks = durationTicks;
            this.feederId = feederId;
            this.remainingTicks = durationTicks;
        }
    }

    private static final Map<Integer, State> ACTIVE = new ConcurrentHashMap<>();

    public static void startMunch(int entityId, int durationTicks, int feederId) {
        ACTIVE.put(entityId, new State(durationTicks, feederId));
    }

    public static State get(int entityId) {
        return ACTIVE.get(entityId);
    }

    public static void tickAll() {
        Iterator<Map.Entry<Integer, State>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, State> entry = it.next();
            State s = entry.getValue();
            s.remainingTicks--;
            if (s.remainingTicks <= 0) {
                it.remove();
            }
        }
    }

    public static void clear() {
        ACTIVE.clear();
    }
}
