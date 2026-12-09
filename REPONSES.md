# SpamGuard - Partie Finale : API Hébergée & Diagnostic Réseau

## Partie A - Exploration de l'API (Tableau des routes)

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---|---|
| `GET` | `/api/sante` | *(aucun)* | `200 OK` | `{"statut": "ok"}` |
| `GET` | `/api/modele` | *(aucun)* | `200 OK` | `{"algorithme": "Naive Bayes", "exactitude": 0.9874, "precision_spam": 0.9927, "rappel_spam": 0.9128, "f1_spam": 0.951, "nb_entrainement": 4459, "nb_test": 1115, "date_entrainement": "2026-11-11 19:17"}` |
| `POST` | `/api/analyser` | `{"texte": "WINNER!! Claim prize now"}` | `200 OK` | `{"spam": true, "label": "spam", "probabilite_spam": 1.0}` |
| `POST` | `/api/analyser` | `{"texte": "   "}` *(texte vide)* | `422 Unprocessable Entity` | `{"status": 422, "message": "Text must be between 1 and 1000 characters."}` |

---

## Partie B - URL de Base & HTTPS
- **URL retenue :** `https://spamguard.sikapal.org/`
- **Remarque sur le slash de fin `/` :** Si l'URL de base ne se termine pas par `/`, Retrofit lève une exception `IllegalArgumentException: baseUrl must end in /: https://spamguard.sikapal.org`.

---

## Partie D - Tableau des Situations d'Erreurs Réseau

| # | Situation provoquée | Méthode appelée | Message / Exception obtenue | Explication |
|---|---|---|---|---|
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException: Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Pas de connexion réseau active pour effectuer la résolution DNS ou émettre des paquets HTTP. |
| 2 | Faute de frappe dans le nom de domaine (`spamguardd.sikapal.org`) | `onFailure` | `UnknownHostException: Unable to resolve host "spamguardd.sikapal.org": No address associated with hostname` | Le serveur DNS ne trouve aucune adresse IP associée au nom de domaine mal orthographié. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `UnknownHostException` / `CLEARTEXT communication to spamguard.sikapal.org not permitted` | Android bloque par défaut le trafic HTTP non chiffré (cleartext) si aucune règle d'exception n'est définie. |
| 4 | Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` | `HTTP Error 404` | Le serveur a bien été atteint, mais aucune route ne correspond à `/api/sant` sur l'API FastAPI. |
| 5 | Analyse d'un texte d'espaces envoyé sans validation | `onResponse` | `Text must be between 1 and 1000 characters.` | L'API a réceptionné la requête mais la validation Pydantic côté serveur a rejeté le texte avec un code HTTP 422. |

---

## Questions de Compréhension

1. **Pourquoi une seule ligne a changé pour passer à l'API hébergée ?**  
   Grâce au principe d'abstraction et de séparation des responsabilités (MVVM + Repository). Retrofit masque les détails de la connexion derrière l'interface `ApiService`, tandis que les composants `Repository`, `ViewModel` et `Activity` consomment des flux de données abstraits (`LiveData`). La couche UI est donc complètement indépendante de l'URL ou du serveur physique.

2. **Pourquoi `10.0.2.2` fonctionnait dans l'émulateur mais pas sur un vrai téléphone ?**  
   `10.0.2.2` est une adresse IP virtuelle de boucle locale (loopback) propre au routeur d'émulation Android (QEMU), redirigeant vers le `localhost` (`127.0.0.1`) du PC hôte. Un téléphone réel est un appareil séparé sur le réseau et tente de contacter son propre système avec `10.0.2.2`, nécessitant l'adresse IP Wi-Fi réelle du PC ou un nom de domaine public.

3. **Quelle est la différence entre `onFailure` et un code 404/422 dans `onResponse` ?**  
   `onFailure` indique un échec au niveau du réseau ou du transport (pas de connexion, timeout, erreur DNS) survenu avant d'avoir reçu une réponse HTTP. `onResponse` avec un code 404/422 indique que la connexion s'est établie avec succès et que le serveur a traité la requête mais a retourné un code d'erreur HTTP.

4. **Pourquoi le fichier `network_security_config.xml` n'est-il plus nécessaire ?**  
   L'API hébergée utilise le protocole sécurisé HTTPS (`https://`), qui chiffre la communication via TLS/SSL. Android autorise nativement tout le trafic HTTPS sans nécessiter de règles de dérogation pour le trafic en clair (`cleartextTrafficPermitted`).
