package me.alexei.blessings.blessing;

import java.util.*;

public class BlessingRegistry {

    private static final Map<String, Blessing> REGISTRY = new LinkedHashMap<>();

    static {
        register(new WrathBlessing());
        register(new ShadowstepBlessing());
        register(new WindwalkerBlessing());
        register(new TimeLockBlessing());
        register(new BrawlerSpiritBlessing());
        register(new LastStandBlessing());
        register(new EternalFlameBlessing());
        register(new PhoenixSoulBlessing());
        register(new SecondWindBlessing());
        register(new SharpshooterBlessing());
        register(new DragonCovenantBlessing());
        register(new DivineAnchorBlessing());
    }

    private static void register(Blessing blessing) {
        REGISTRY.put(blessing.getId().toLowerCase(), blessing);
    }

    public static Blessing getById(String id) {
        return REGISTRY.get(id.toLowerCase());
    }

    public static Collection<Blessing> getAll() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public static List<Blessing> getAllList() {
        return new ArrayList<>(REGISTRY.values());
    }
}
