# Installation

## Cloner le repository

```bash
git clone https://github.com/Jebaliomar/Esprit-PI-3A46--2526-SkillORA.git
cd Esprit-PI-3A46--2526-SkillORA/skillora-web-symfony
```

## Installer et lancer Symfony

```bash
composer install
cp .env.example .env
php bin/console doctrine:migrations:migrate
symfony serve
```

Si la base de donnees n'existe pas encore :

```bash
php bin/console doctrine:database:create
php bin/console doctrine:migrations:migrate
```

## Installer et lancer JavaFX

```bash
cd ../skillora-desktop-javafx/desktop
mvn clean javafx:run
```
