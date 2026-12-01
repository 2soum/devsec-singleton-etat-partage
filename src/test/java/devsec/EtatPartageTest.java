package devsec;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class EtatPartageTest {

    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    @AfterEach
    void fermer() {
        pool.shutdownNow();
        ConfigVulnerable.reset();
    }

    static void attendre(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    // scenario : alice lance sa requete, pendant son appel a la base bob fait la sienne
    String scenarioAliceBob(java.util.function.BiFunction<String, Runnable, String> servlet) throws Exception {
        CountDownLatch aliceDansLaBase = new CountDownLatch(1);
        CountDownLatch bobFini = new CountDownLatch(1);

        Future<String> alice = pool.submit(() -> servlet.apply("alice", () -> {
            aliceDansLaBase.countDown();
            attendre(bobFini);
        }));

        attendre(aliceDansLaBase);
        String bob = servlet.apply("bob", () -> { });
        assertEquals("Profil de bob", bob);
        bobFini.countDown();

        return alice.get();
    }

    // --- 1. etat de requete dans une servlet (MSC11-J, CWE-488) ---

    @Test
    void vulnerable_alice_voit_le_profil_de_bob() throws Exception {
        var servlet = new ProfilServletVulnerable();
        assertEquals("Profil de bob", scenarioAliceBob(servlet::afficherProfil));
    }

    @Test
    void securise_alice_voit_son_profil() throws Exception {
        var servlet = new ProfilServletSecurisee();
        assertEquals("Profil de alice", scenarioAliceBob(servlet::afficherProfil));
    }

    @Test
    void securise_un_seul_utilisateur_ok() {
        assertEquals("Profil de alice", new ProfilServletSecurisee().afficherProfil("alice", () -> { }));
    }

    // --- 2. singleton paresseux non synchronise (MSC07-J, CWE-543) ---

    @Test
    void vulnerable_deux_singletons_crees() throws Exception {
        CyclicBarrier lesDeuxOntTesteNull = new CyclicBarrier(2);
        ConfigVulnerable.pauseApresTest = () -> {
            try {
                lesDeuxOntTesteNull.await();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        Future<ConfigVulnerable> a = pool.submit(ConfigVulnerable::getInstance);
        Future<ConfigVulnerable> b = pool.submit(ConfigVulnerable::getInstance);

        assertNotSame(a.get(), b.get());
        assertEquals(2, ConfigVulnerable.instancesCreees.get());
    }

    @Test
    void securise_une_seule_instance_avec_50_threads() throws Exception {
        ExecutorService gros = Executors.newFixedThreadPool(50);
        List<Callable<ConfigSecurisee>> appels = java.util.Collections.nCopies(50, ConfigSecurisee::getInstance);
        Set<ConfigSecurisee> vues = new HashSet<>();
        for (Future<ConfigSecurisee> f : gros.invokeAll(appels)) {
            vues.add(f.get());
        }
        gros.shutdown();

        assertEquals(1, vues.size());
        assertEquals(1, ConfigSecurisee.instancesCreees.get());
    }

    // --- 3. ThreadLocal pas nettoye dans un pool de threads ---

    @Test
    void vulnerable_l_invite_herite_d_alice() throws Exception {
        ExecutorService unSeulThread = Executors.newSingleThreadExecutor();
        assertEquals("Bonjour alice", unSeulThread.submit(() -> SessionContexte.traiterVulnerable("alice")).get());
        // requete suivante, sans connexion, sur le MEME thread
        assertEquals("Bonjour alice", unSeulThread.submit(() -> SessionContexte.traiterVulnerable(null)).get());
        unSeulThread.shutdown();
    }

    @Test
    void securise_l_invite_reste_invite() throws Exception {
        ExecutorService unSeulThread = Executors.newSingleThreadExecutor();
        assertEquals("Bonjour alice", unSeulThread.submit(() -> SessionContexte.traiterSecurise("alice")).get());
        assertEquals("Bonjour invite", unSeulThread.submit(() -> SessionContexte.traiterSecurise(null)).get());
        unSeulThread.shutdown();
    }
}
