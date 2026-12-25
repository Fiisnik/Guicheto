# Guicheto

Click & Collect partagé par plusieurs commerces alimentaires. Le client commande, paie et retire à l'heure choisie, sans qu'un produit soit vendu deux fois ni qu'un commerce voie les données d'un autre.

**En construction.** Aujourd'hui, le dépôt contient la conception et le socle du backend : démarrage, base de données avec deux rôles, accès fermés par défaut, contrôles de qualité. Aucune fonctionnalité pour les clients ou les commerçants n'est encore écrite.

## Lancer

Il faut Docker. Copier `.env.example` en `.env`, y choisir trois mots de passe, puis :

```
docker compose up --build
```

- État de l'application : http://localhost:8080/actuator/health
- Description de l'API, vide pour l'instant : http://localhost:8080/swagger-ui.html

`docker compose down -v` arrête tout et efface la base.

## Tester

Il faut Java 25 et Docker. Maven se télécharge tout seul.

```
cd backend
./mvnw verify                 tout, comme avant d'envoyer du code
./mvnw verify -DskipITs       qualité et tests rapides, sans Docker
./mvnw verify -Pconteneurs    seulement les tests avec PostgreSQL
./mvnw spotless:apply         remet le code en forme
```

Sous PowerShell : `.\mvnw.cmd`. La CI lance les deux commandes du milieu, en parallèle.

## Comprendre

- [Architecture du backend](docs/architecture.md)
- [Vocabulaire du métier](docs/vocabulaire.md)
- [Récits et critères d'acceptation](docs/recits.md)
