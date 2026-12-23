package net.hhdsj.changed_creatures.util;

public class MathUtil {
    public static float process(float min, float max, float now) {
        if (max <= min) return 0f;
        if (now <= min) return 0f;
        if (now >= max) return 1f;
        return (now - min) / (max - min);
    }
}
