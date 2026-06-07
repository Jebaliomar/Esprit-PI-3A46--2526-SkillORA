# SkillORA Desktop JavaFX

Ce module contient l'application desktop JavaFX de SkillORA. Il complete le module web Symfony avec une interface desktop pour la gestion des utilisateurs, cours, evaluations, rendez-vous, forums, reservations, salles, paiements et services intelligents.

## Technologies utilisees

- Java 17+
- JavaFX 21
- Maven
- MySQL / MariaDB
- JDBC
- FXML et CSS JavaFX

## Prerequis

- JDK 17 ou plus recent
- IntelliJ IDEA
- Maven 3.9+
- MySQL ou MariaDB
- JavaFX SDK si votre configuration IntelliJ ne telecharge pas les dependances Maven automatiquement

## Installation

Depuis la racine du repository :

```bash
cd skillora-desktop-javafx
mvn clean install
```

Configurer ensuite la base de donnees et les services optionnels dans des fichiers locaux non pousses sur GitHub.

## Lancement depuis IntelliJ IDEA

1. Ouvrir le dossier `skillora-desktop-javafx/` dans IntelliJ IDEA.
2. Verifier que le Project SDK utilise un JDK 17+.
3. Laisser IntelliJ importer le projet Maven depuis `pom.xml`.
4. Configurer les fichiers locaux de configuration si necessaire.
5. Lancer la classe `tn.esprit.mains.MainFxLauncher` ou executer la configuration Maven `javafx:run`.

## Lancement avec Maven

```bash
cd skillora-desktop-javafx
mvn clean install
mvn javafx:run
```

## Configuration base de donnees

Le fichier `src/main/resources/db.properties` contient des valeurs exemples :

```properties
db.url=jdbc:mysql://127.0.0.1:3306/skillora?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=db_user
db.password=db_password
```

Adapter ces valeurs en local avant de lancer l'application. Ne jamais pousser un vrai mot de passe, token, secret ou fichier `.env`.

## Configuration des services externes

Les fichiers `config.properties`, `mail.properties` et `twilio.properties` utilisent uniquement des placeholders. Les vraies valeurs doivent rester locales ou etre injectees via variables d'environnement.

Un exemple local est disponible dans `app.properties.example` pour les parametres applicatifs non suivis.

## Captures d'ecran / demo

Les captures d'ecran du module peuvent etre ajoutees dans `../demo/screenshots/`.

Ne pas pousser de grosses videos dans Git. Utiliser plutot un lien Google Drive ou YouTube dans le README principal.
