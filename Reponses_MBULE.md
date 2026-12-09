 Travaux Dirigés:Développement des Services et Applications Mobiles (Partie Finale)

Nom :MBULE MELLE UNISE

 Partie A 

 1. Réponse directe de /api/sante
En ouvrant l'URL https://spamguard.sikapal.org/api/sante, le serveur retourne l'objet JSON suivant :
json
{"statut": "ok"}

 3. Tableau récapitulatif des routes 

 Méthode  URL  Corps envoyé (JSON)  Code HTTP reçu  Réponse (JSON) 

 GET  /api/sante Aucun 200 {"statut": "ok"} "string"
 GET  /api/modele Aucun 200  Informations sur le modèle (algorithme, précision, etc.) "string"
POST  /api/analyser  {"texte": "Votre message ici"}  200 {"spam": true, "label": "spam", "probabilite_spam": 0.98} 
 POST /api/analyser avec texte vide  {"texte": ""}  422  {"detail": [{"loc": ["body", "texte"], "msg": "...", "type": "...", "input": "", "ctx": {}}]} |

 4. Repérage dans le projet Android 
5. Interface Java décrivant les appels :network/ApiService.java (contient les annotations Retrofit @GET, @POST, etc.). 
6. Classe Java correspondant à la réponse de /api/analyser:model/ReponseAnalyse.java (mappée automatiquement par Gson à partir des clés spam, label et probabilite_spam).



 Partie B - Faire pointer l'app vers le serveur

Ligne modifiée :** Dans le client Retrofit, RetrofitClient.java, remplacement de l'URL locale http://10.0.2.2:8000/ par https://spamguard.sikapal.org/.
Que se passe-t-il si on oublie le  à la fin de l'URL de base ?  
  Retrofit lève une exception IllegalArgumentException au démarrage avec le message :  
  baseUrl must end in : https://spamguard.sikapal.org



 Partie D - Comprendre les erreurs réseau

2. Tableau des situations d'erreur provoquées

 Situation provoquée  Méthode appelée  onFailure Message ou exception obtenue  Explication en une phrase 

1 Téléphone en mode avion  onFailure  UnknownHostException : Unable to resolve host "spamguard.sikapal.org"  Aucune connexion réseau n'est disponible sur l'appareil pour effectuer la requête DNS et joindre le serveur. 
2 Faute de frappe dans le nom de domaine  onFailure  UnknownHostException : Unable to resolve host "spamguard.sikapall.org"  Le serveur DNS ne trouve aucune adresse IP associée à ce nom de domaine inexistant. 
3 URL en http:// au lieu de https://  onFailure  UnknownServiceException : CLEARTEXT communication to spamguard.sikapal.org not permitted by network security policy  Android bloque par défaut le trafic HTTP non chiffré (en clair) depuis Android 9 (API 28) lorsque `network_security_config` est retiré. 
4 Chemin erroné dans ApiService (api/sant)  onResponse  Code HTTP 404 (Not Found - {"detail": "Not Found"})  Le serveur a bien reçu la requête HTTP, mais la route demandée n'existe pas dans l'API FastAPI. 

5 Analyse d'un texte composé uniquement d'espaces  onResponse  Code HTTP 422 (Unprocessable Entity - Validation Error)  Le serveur a reçu la requête mais a rejeté les données envoyées car elles ne respectent pas les règles de validation Pydantic. 



 Questions de compréhension

1. Pourquoi le reste du code (modèles, ViewModel, écrans) n'a-t-il pas eu besoin d'être modifié en passant de l'API locale à l'API hébergée ?
Grâce à l'architecture MVVMet à la séparation des responsabilités : le code métier et l'interface utilisateur dépendent uniquement du contrat d'interface de l'API (les routes, les méthodes HTTP et la structure JSON des requêtes/réponses). Comme le code serveur déployé sur https://spamguard.sikapal.org est strictement identique à celui exécuté en local, la structure des données échangées ne change pas ; seule l'adresse de destination (BASE_URL) dans la couche réseau doit être mise à jour.

 2. Pourquoi l'adresse 10.0.2.2 fonctionnait-elle dans l'émulateur, mais pas sur un vrai téléphone ?
L'adresse IP 10.0.2.2 est une adresse de bouclage spéciale créée exclusivement par l'émulateur Android pour rediriger le trafic vers le localhost 127.0.0.0 de l'ordinateur hôte sur lequel il tourne. Sur un vrai téléphone physique connecté en Wi-Fi ou en 4G, cette adresse n'est pas routée vers le PC de développement et ne correspond à aucun serveur accessible.

 3. Quelle est la différence entre un appel qui arrive dans onFailure et une réponse 404 ou 422 qui arrive dans onResponse?
onFailure est déclenché lorsqu'il y a un problème au niveau transport/réseau ou de désérialisation : la requête n'a pas pu atteindre le serveur ou aucune réponse HTTP valide n'a été reçue (absence d'internet, timeout, erreur DNS, certificat SSL invalide, JSON malformé).
onResponse est déclenché dès lors que la communication réseau avec le serveur a abouti et que le serveur a renvoyé une réponse HTTP complète, quel que soit son code de statut (même s'il s'agit d'une erreur applicative comme 404 Not Found ou 422 Validation Error, d'où la nécessité de vérifier response.isSuccessful()).

4. Pourquoi n'avez-vous plus besoin du fichier network_security_config.xml ?
Ce fichier servait uniquement à autoriser explicitement le trafic HTTP en clair (cleartextTrafficPermitted="true") vers l'adresse locale 
10.0.2.2 durant le développement. L'API hébergée étant désormais accessible via HTTPS (avec un certificat SSL/TLS valide), le trafic est chiffré et respecte nativement la politique de sécurité par défaut d'Android.

                                                                  Captures d'ecrans
![img.png](img.png)
![img_1.png](img_1.png)
![img_2.png](img_2.png)
![img_3.png](img_3.png)
![img_4.png](img_4.png)
![img_5.png](img_5.png)
![img_6.png](img_6.png)