# SkillORA

SkillORA est une plateforme educative realisee dans le cadre du projet d'integration ESPRIT 3A46. Le projet regroupe une application web Symfony et une application desktop JavaFX dans un repository monorepo unique. La solution vise a faciliter la gestion de cours, d'evaluations, de rendez-vous, de forums et de services intelligents autour de l'apprentissage. Le module web fournit l'interface principale, la gestion des utilisateurs, les fonctionnalites pedagogiques et les integrations externes. Le module JavaFX complete l'ecosysteme avec une application desktop. La documentation du repository explique l'installation, l'architecture, la base de donnees et les captures d'ecran attendues.

## Technologies utilisees

- PHP 8.2+, Symfony 6.4, Doctrine ORM, Twig
- Composer, Symfony CLI
- MySQL ou MariaDB
- Java, JavaFX, Maven
- HTML, CSS, JavaScript, Tailwind CSS
- Git et GitHub

## Structure du repository

```text
Esprit-PI-3A46--2526-SkillORA/
|-- README.md
|-- .gitignore
|-- .env.example
|-- docs/
|-- demo/
|-- skillora-web-symfony/
`-- skillora-desktop-javafx/
```

## Lancer le projet Symfony

```bash
cd skillora-web-symfony
composer install
cp .env.example .env
php bin/console doctrine:database:create
php bin/console doctrine:migrations:migrate
symfony serve
```

Alternative sans Symfony CLI :

```bash
php -S localhost:8000 -t public/
```

## Module Desktop JavaFX

Chemin :

```text
skillora-desktop-javafx/
```

Commandes de lancement :

```bash
cd skillora-desktop-javafx
mvn clean install
mvn javafx:run
```

Le projet desktop est un module Maven JavaFX. Il peut aussi etre ouvert dans IntelliJ IDEA en important le dossier `skillora-desktop-javafx/`, puis en lancant la classe `tn.esprit.mains.MainFxLauncher`.

Configurer les variables locales necessaires dans des fichiers locaux ignores par Git, comme `app.properties`, ou via les variables d'environnement de la machine. Ces fichiers ne doivent jamais etre pousses sur GitHub.

Documentation detaillee : `docs/javafx-installation.md`.

## Auteurs

Projet realise par les etudiants de la classe 3A46 - Annee universitaire 2025-2026 :

- Omar Jebali
- Sarra Souidi
- Rayen Doggaz
- Nidhal Messaoudi
- Yesser Boubakri
- Alaeddine Rezgui

## Encadrante

Tuteur / Encadrante : Sana Fayechi
                      Omar fitouri 
                      Meriem MRIRI 
                      Asma AYARI

## Annee universitaire

2025-2026
