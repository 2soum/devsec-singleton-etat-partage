# Singleton, etat partage et sessions - DevSec ALTN96

Demo en Java de donnees d'un utilisateur qui fuient vers un autre (CWE-488, CERT MSC11-J) et d'un singleton cree deux fois (CWE-543, CERT MSC07-J), avec les corrections.

- `ProfilServletVulnerable` / `ProfilServletSecurisee` : donnee de requete dans un champ de l'instance partagee vs variable locale
- `ConfigVulnerable` / `ConfigSecurisee` : singleton paresseux non synchronise vs classe interne d'initialisation (holder)
- `SessionContexte` : ThreadLocal pas nettoye dans un pool de threads vs `remove()` dans un `finally`
- `EtatPartageTest` : les memes scenarios sur les deux versions (entrelacement force avec des latchs, donc deterministe)
- `DemoCharge` : 8 threads, 100 000 requetes, sans rien forcer
- `python/etat_partage.py` : le meme bug en Python (variable de module) et la correction (variable locale / ContextVar)

## Lancer

```
mvn test
mvn -q compile && java -cp target/classes devsec.DemoCharge
python3 python/etat_partage.py
```

JDK 25, Maven, JUnit 5, Python 3.
