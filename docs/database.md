# Base de donnees

Le module Symfony utilise Doctrine ORM avec MySQL ou MariaDB.

## Configuration

Configurer la connexion locale dans `skillora-web-symfony/.env` :

```env
DATABASE_URL="mysql://db_user:db_password@127.0.0.1:3306/skillora?serverVersion=8.0.32&charset=utf8mb4"
```

## Commandes utiles

```bash
php bin/console doctrine:database:create
php bin/console doctrine:migrations:migrate
php bin/console doctrine:schema:validate
```

Les migrations Doctrine sont stockees dans `skillora-web-symfony/migrations`.
