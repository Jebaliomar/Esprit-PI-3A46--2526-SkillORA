# Installation du module JavaFX

Ce guide explique comment ouvrir, configurer et lancer le module desktop JavaFX de SkillORA.

## Ouvrir dans IntelliJ IDEA

1. Ouvrir IntelliJ IDEA.
2. Choisir `File > Open`.
3. Selectionner le dossier `skillora-desktop-javafx/`.
4. Confirmer l'import Maven lorsque IntelliJ detecte le fichier `pom.xml`.
5. Attendre le telechargement des dependances Maven.

## Version JDK

Utiliser un JDK 17 ou plus recent.

Dans IntelliJ IDEA :

1. Ouvrir `File > Project Structure`.
2. Selectionner `Project`.
3. Choisir un SDK JDK 17+.
4. Verifier que le language level correspond au JDK 17 ou plus.

## Configuration JavaFX

Le projet utilise Maven et declare JavaFX dans `pom.xml`.

Dans la majorite des cas, aucune configuration manuelle du JavaFX SDK n'est necessaire. Si IntelliJ ne resout pas JavaFX automatiquement :

1. Installer le JavaFX SDK compatible avec votre JDK.
2. Ajouter le SDK dans les libraries IntelliJ.
3. Verifier que Maven recharge le projet.

## Configuration base de donnees

Le module utilise MySQL / MariaDB via JDBC.

Configurer `src/main/resources/db.properties` avec les valeurs locales :

```properties
db.url=jdbc:mysql://127.0.0.1:3306/skillora?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=db_user
db.password=db_password
```

Remplacer `db_user` et `db_password` par les identifiants locaux. Ne jamais pousser de vrais credentials.

## Configuration des services externes

Les fichiers de configuration suivis par Git doivent contenir uniquement des placeholders.

Pour les valeurs locales sensibles, utiliser :

- variables d'environnement
- `app.properties` local ignore par Git
- fichiers locaux ignores par `.gitignore`

Exemple :

```bash
copy app.properties.example app.properties
```

Puis modifier `app.properties` localement.

## Lancement depuis IntelliJ IDEA

1. Ouvrir le module `skillora-desktop-javafx/`.
2. Verifier le JDK 17+.
3. Recharger Maven.
4. Lancer `tn.esprit.mains.MainFxLauncher`.

## Lancement avec Maven

Depuis la racine du repository :

```bash
cd skillora-desktop-javafx
mvn clean install
mvn javafx:run
```

## Captures et demo

Les captures d'ecran doivent etre placees dans `demo/screenshots/`.

Les videos lourdes ne doivent pas etre poussees dans Git. Ajouter plutot un lien Google Drive ou YouTube dans le README.
