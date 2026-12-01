package devsec;

import java.util.concurrent.atomic.AtomicInteger;

// singleton "paresseux" sans synchronisation
public class ConfigVulnerable {

    static final AtomicInteger instancesCreees = new AtomicInteger();
    static Runnable pauseApresTest = () -> { }; // pour forcer l'entrelacement dans les tests

    private static ConfigVulnerable instance;

    private ConfigVulnerable() {
        instancesCreees.incrementAndGet();
    }

    // VULNERABLE : deux threads peuvent voir instance == null en meme temps
    public static ConfigVulnerable getInstance() {
        if (instance == null) {
            pauseApresTest.run();
            instance = new ConfigVulnerable();
        }
        return instance;
    }

    static void reset() {
        instance = null;
        instancesCreees.set(0);
        pauseApresTest = () -> { };
    }
}
