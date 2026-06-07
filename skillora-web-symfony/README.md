# SkillORA Web Symfony

Ce module contient l'application web Symfony de SkillORA. Il gere les utilisateurs, les cours, les evaluations, les rendez-vous, le forum, les notifications et plusieurs integrations externes liees aux services IA, au mail, au calendrier et aux SMS.

## Prerequis

- PHP 8.1+
- Composer
- Symfony CLI
- MySQL ou MariaDB

## Installation

```bash
composer install
cp .env.example .env
php bin/console doctrine:database:create
php bin/console doctrine:migrations:migrate
```

## Lancement

Avec Symfony CLI :

```bash
symfony serve
```

Sans Symfony CLI :

```bash
php -S localhost:8000 -t public/
```

## Variables d'environnement

Copier `.env.example` vers `.env`, puis configurer uniquement en local :

- `APP_ENV`
- `APP_SECRET`
- `DATABASE_URL`
- `MAILER_DSN`
- `GOOGLE_CLIENT_ID`
- `GOOGLE_CLIENT_SECRET`
- `GOOGLE_CALENDAR_API_KEY`
- `OPENAI_API_KEY`
- `GEMINI_API_KEY`
- `GROQ_API_KEY`
- `GROQ_MODEL`
- `GROQ_MODEL_ID`
- `HUGGINGFACE_API_KEY`
- `PLAGIARISMSEARCH_API_KEY`
- `PLAGIARISMSEARCH_ENDPOINT`
- `TWILIO_ACCOUNT_SID`
- `TWILIO_AUTH_TOKEN`
- `TWILIO_FROM_NUMBER`

Ne jamais pousser `.env`, `.env.local`, des mots de passe, des tokens ou des cles API.

## Commandes utiles

```bash
composer install
composer update
php bin/console cache:clear
php bin/console doctrine:database:create
php bin/console doctrine:migrations:migrate
php bin/console doctrine:schema:validate
php bin/console debug:router
php bin/console debug:container
symfony serve
```
