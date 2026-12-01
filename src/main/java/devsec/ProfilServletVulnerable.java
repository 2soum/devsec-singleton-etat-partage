package devsec;

// une servlet n'a qu'UNE instance, partagee par toutes les requetes (tous les threads)
public class ProfilServletVulnerable {

    // VULNERABLE : donnee de la requete rangee dans un champ de l'instance partagee
    private String utilisateur;

    // appelBase = l'appel lent a la base de donnees (on le passe en parametre pour les tests)
    public String afficherProfil(String utilisateurConnecte, Runnable appelBase) {
        this.utilisateur = utilisateurConnecte;
        appelBase.run();
        return "Profil de " + this.utilisateur;
    }
}
