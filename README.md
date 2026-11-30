# Game Night — Application Android

Application mobile Android de choix social permettant à un groupe d'amis de créer une session de vote par code d'accès et de choisir ensemble le jeu de la soirée.

## Stack technique

- **Kotlin** + **Jetpack Compose** (Android SDK 36, minSdk 26)
- **Retrofit 2** + **Gson** pour la consommation de l'API REST (backend **FastAPI**)

## Architecture

```text
app/src/main/java/com/example/gamenight/
├── api/          # Clients Retrofit (GameApi, VoteSessionApi)
├── controller/   # Orchestration applicative
├── dto/          # Modèles d'échange (GameDao, VoteDao, VotingSessionDao)
├── interfaces/   # Contrats métier (IAccessCodeGen, IPrefAggregation)
├── models/       # Entités métier
├── services/     # Logique applicative
├── views/        # Écrans Jetpack Compose
└── ui/theme/     # Thème Material / typographie
```

## Configuration locale

Définir l'URL de l'API dans `local.properties` à la racine du projet (ignoré par Git) :

```properties
API_BASE_URL=http://10.0.2.2:8080/
```

Ouvrir ensuite le projet dans Android Studio et lancer la configuration `app`.
