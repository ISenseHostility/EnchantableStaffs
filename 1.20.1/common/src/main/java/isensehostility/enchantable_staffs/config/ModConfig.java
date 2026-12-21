package isensehostility.enchantable_staffs.config;

import net.blay09.mods.balm.api.Balm;

/**
 * Cached access to the active (server-synced) config and the client config.
 * <p>
 * Balm builds a fresh object on every {@code getActiveConfig} call, and some of
 * our values are read every tick (or every frame), so each instance is cached and
 * rebuilt at most once per second, or right away when Balm reports a (re)load.
 */
public final class ModConfig {
    private static final long REFRESH_NANOS = 1_000_000_000L;

    private static final Cached<StaffConfig> COMMON = new Cached<>(StaffConfig.class, new StaffConfig());
    private static final Cached<StaffClientConfig> CLIENT = new Cached<>(StaffClientConfig.class, new StaffClientConfig());

    private ModConfig() {
    }

    public static void register() {
        Balm.getConfig().registerConfig(StaffConfig.class);
        Balm.getConfig().registerConfig(StaffClientConfig.class);
    }

    public static StaffConfig get() {
        return COMMON.get();
    }

    /** This player's own settings (HUD). Only meaningful on the client. */
    public static StaffClientConfig client() {
        return CLIENT.get();
    }

    public static void invalidate() {
        COMMON.invalidate();
        CLIENT.invalidate();
    }

    private static final class Cached<T> {
        private final Class<T> type;
        private final T defaults;
        private volatile T cached;
        private volatile long cachedAt;

        Cached(Class<T> type, T defaults) {
            this.type = type;
            this.defaults = defaults;
        }

        T get() {
            T config = cached;
            long now = System.nanoTime();
            if (config == null || now - cachedAt > REFRESH_NANOS) {
                config = Balm.getConfig().getActiveConfig(type);
                if (config == null) {
                    // Not loaded yet: use the defaults, and ask again next time.
                    return defaults;
                }
                cached = config;
                cachedAt = now;
            }
            return config;
        }

        void invalidate() {
            cached = null;
        }
    }
}
