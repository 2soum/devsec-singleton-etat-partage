import threading
from contextvars import ContextVar

# meme bug qu'en Java : une variable de module est partagee par tous les threads
# (Flask, Django, un serveur web en threads...)
utilisateur_courant = None


def profil_vulnerable(utilisateur, appel_base):
    global utilisateur_courant
    utilisateur_courant = utilisateur
    appel_base()
    return "Profil de " + utilisateur_courant


# correction : variable locale, ou ContextVar si on veut un "contexte de requete"
utilisateur_ctx = ContextVar("utilisateur")


def profil_securise(utilisateur, appel_base):
    utilisateur_ctx.set(utilisateur)
    appel_base()
    return "Profil de " + utilisateur_ctx.get()


def scenario(fonction):
    alice_dans_la_base = threading.Event()
    bob_fini = threading.Event()
    resultat = {}

    def requete_alice():
        def base():
            alice_dans_la_base.set()
            bob_fini.wait()
        resultat["alice"] = fonction("alice", base)

    t = threading.Thread(target=requete_alice)
    t.start()
    alice_dans_la_base.wait()
    fonction("bob", lambda: None)
    bob_fini.set()
    t.join()
    return resultat["alice"]


print("vulnerable : alice voit ->", scenario(profil_vulnerable))
print("securise   : alice voit ->", scenario(profil_securise))
