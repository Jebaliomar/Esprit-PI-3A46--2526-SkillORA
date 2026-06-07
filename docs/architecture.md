# Architecture

SkillORA est organise en monorepo afin de centraliser les modules du projet ESPRIT dans un seul repository GitHub.

```text
Esprit-PI-3A46--2526-SkillORA/
|-- docs/                  Documentation du projet
|-- demo/                  Supports de demonstration
|-- skillora-web-symfony/  Application web Symfony
`-- skillora-desktop-javafx/ Application desktop JavaFX
```

Le module Symfony suit une organisation classique Symfony : controleurs dans `src/Controller`, entites dans `src/Entity`, repositories dans `src/Repository`, configuration dans `config`, templates Twig dans `templates`, migrations Doctrine dans `migrations` et ressources publiques dans `public`.

Le module JavaFX est un projet Maven situe dans `skillora-desktop-javafx/desktop`.
