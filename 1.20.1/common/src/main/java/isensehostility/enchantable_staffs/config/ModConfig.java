package isensehostility.enchantable_staffs.config;

import net.blay09.mods.balm.api.Balm;

/**
 * Cached access to the active (server-synced) config.
 * <p>
 * Balm builds a fresh object on every {@code getActiveConfig} call, and some of
 * our values are read every tick, so the instance is cached and rebuilt at most
 * once per second, or right away when Balm reports a (re)load.
 */
public final class ModConfig {
    private static final long REFRESH_NANOS = 1_000_000_000L;

    private static volatile StaffConfig cached;
    private static volatile long cachedAt;

    private ModConfig() {
    }

    public static void register() {
        Balm.getConfig().registerConfig(StaffConfig.class);
    }

    public static StaffConfig get() {
        StaffConfig config = cached;
        long now = System.nanoTime();
        if (config == null || now - cachedAt > REFRESH_NANOS) {
            config = Balm.getConfig().getActiveConfig(StaffConfig.class);
            cached = config;
            cachedAt = now;
        }
        return config;
    }

    public static void invalidate() {
        cached = null;
    }
}
