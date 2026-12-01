package devsec;

// l'utilisateur de la requete en cours, range dans un ThreadLocal
// (les serveurs reutilisent les memes threads d'une requete a l'autre : pool)
public class SessionContexte {

    private static final ThreadLocal<String> utilisateur = new ThreadLocal<>();

    private static String accueil() {
        String u = utilisateur.get();
        return "Bonjour " + (u == null ? "invite" : u);
    }

    // VULNERABLE : on ne nettoie jamais le ThreadLocal
    public static String traiterVulnerable(String utilisateurConnecte) {
        if (utilisateurConnecte != null) {
            utilisateur.set(utilisateurConnecte);
        }
        return accueil();
    }

    // CORRIGE : remove() dans un finally, a la fin de chaque requete
    public static String traiterSecurise(String utilisateurConnecte) {
        try {
            if (utilisateurConnecte != null) {
                utilisateur.set(utilisateurConnecte);
            }
            return accueil();
        } finally {
            utilisateur.remove();
        }
    }
}
