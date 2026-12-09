# Questions de cours et Réponses - SpamGuard

## 1. Conservation de l'historique des analyses (Étape 5)
**Question :** Fermez complètement l'application puis rouvrez-la. Que devient l'historique ? Pourquoi ? Comment le conserver (pensez au TP « Carnet de Personnes ») ?

**Réponse :**
- **Comportement observé :** Lors de la fermeture complète de l'application (arrêt du processus dans les applications récentes), l'historique des analyses est réinitialisé et devient vide au redémarrage.
- **Raison :** L'historique est actuellement conservé uniquement en mémoire vive (`in-memory`) dans la variable `MutableLiveData<List<Analyse>>` de l'instance `AnalyseRepository` (singleton Java). La durée de vie de ces données est donc strictement liée à celle du processus de l'application.
- **Solution de persistence :** Pour conserver l'historique après la fermeture de l'application, il faudrait intégrer une base de données SQLite locale avec la bibliothèque ORM **Room** (ou éventuellement `SharedPreferences` / fichiers JSON locaux), sur le même modèle que le TP *Carnet de Personnes*. Ainsi, chaque analyse effectuée serait insérée dans une table `analyse` et le `Repository` chargerait l'historique depuis la base de données au démarrage de l'app.

---

## 2. Test d'un SMS d'arnaque en français (Étape 4)
**Analyse et constatation :**
- **Test effectué :** SMS d'arnaque en français : *"Félicitations ! Vous avez été tiré au sort pour gagner un iPhone 15 Pro. Cliquez d'urgence sur http://bit.ly/recuperer-lot"*.
- **Constat :** Le modèle classe parfois ce message comme `Message fiable` ou avec un faible niveau de confiance.
- **Explication :** Le modèle de classification (`LogisticRegression` / `NaiveBayes`) a été entraîné exclusivement sur le jeu de données `SMS Spam Collection` (UCI), composé quasi-intégralement de messages rédigés en **anglais**. Les mots-clés prédictifs ("claim", "free", "winner", "call") sont en anglais. Par conséquent, les termes d'arnaque en français ne sont pas reconnus comme suspects par le vectoriseur TF-IDF du modèle. Pour résoudre ce problème, il faudrait réentraîner le modèle sur un jeu de données bilingue ou francophone.
