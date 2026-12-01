package devsec;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

// sans rien forcer : 8 threads, 100 000 requetes, on compte les profils qui ne sont pas les bons
// java -cp target/classes devsec.DemoCharge
public class DemoCharge {

    public static void main(String[] args) throws Exception {
        System.out.println("vulnerable : " + fuites(new ProfilServletVulnerable()::afficherProfil) + " mauvais profils");
        System.out.println("securise   : " + fuites(new ProfilServletSecurisee()::afficherProfil) + " mauvais profils");
    }

    static int fuites(java.util.function.BiFunction<String, Runnable, String> servlet) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        AtomicInteger mauvais = new AtomicInteger();
        for (int i = 0; i < 100_000; i++) {
            String user = "user" + i;
            pool.submit(() -> {
                String page = servlet.apply(user, Thread::yield); // petit appel "base de donnees"
                if (!page.equals("Profil de " + user)) {
                    mauvais.incrementAndGet();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, java.util.concurrent.TimeUnit.MINUTES);
        return mauvais.get();
    }
}
