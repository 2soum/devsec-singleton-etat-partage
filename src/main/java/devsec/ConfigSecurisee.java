package devsec;

import java.util.concurrent.atomic.AtomicInteger;

// CORRIGE : classe interne d'initialisation (holder), la JVM garantit une seule creation
public class ConfigSecurisee {

    static final AtomicInteger instancesCreees = new AtomicInteger();

    private ConfigSecurisee() {
        instancesCreees.incrementAndGet();
    }

    private static class Holder {
        static final ConfigSecurisee INSTANCE = new ConfigSecurisee();
    }

    public static ConfigSecurisee getInstance() {
        return Holder.INSTANCE;
    }
}
