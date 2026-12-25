package dev.pulseac.data;

import net.minecraft.util.math.Box;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class PositionHistory {
    private static final int MAX_SAMPLES = 15;
    private final Deque<Sample> samples = new ArrayDeque<>(MAX_SAMPLES);

    public record Sample(long timestampMs, Box box) {}

    public void record(Box box, long nowMs) {
        samples.addLast(new Sample(nowMs, box));
        while (samples.size() > MAX_SAMPLES) {
            samples.pollFirst();
        }
    }

    public List<Box> getBoxesInWindow(long nowMs, int latencyMs, Box fallback) {
        List<Box> result = new ArrayList<>();
        long windowStart = nowMs - Math.min(450L, Math.max(80L, latencyMs + 75L));
        long windowEnd = nowMs + 25L;
        for (Sample s : samples) {
            if (s.timestampMs() >= windowStart && s.timestampMs() <= windowEnd) {
                result.add(s.box());
            }
        }
        if (result.isEmpty() && fallback != null) {
            result.add(fallback);
        }
        return result;
    }

    public void clear() {
        samples.clear();
    }
}
