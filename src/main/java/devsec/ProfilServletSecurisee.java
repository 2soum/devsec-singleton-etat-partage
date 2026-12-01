package devsec;

public class ProfilServletSecurisee {

    // CORRIGE : aucun champ, la donnee reste dans une variable locale (propre au thread)
    public String afficherProfil(String utilisateurConnecte, Runnable appelBase) {
        String utilisateur = utilisateurConnecte;
        appelBase.run();
        return "Profil de " + utilisateur;
    }
}
