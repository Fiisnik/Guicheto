# Architecture du backend

État : **validée le 25 décembre 2026**, avant l'écriture du code.

En une phrase : une seule application, six modules, trois couches par module. Réserver se fait dans une seule transaction PostgreSQL, et rien d'extérieur (Stripe, email) n'est appelé pendant une transaction.

## 1. Les modules

| Module | Agrégats | Règles protégées |
|---|---|---|
| `boutiques` | `Commerce`, `CompteCommercant` | Adresse web unique. Un compte appartient à un seul commerce. |
| `catalogue` | `Produit`, `Stock` | Prix positif. **Le disponible n'est jamais négatif.** |
| `creneaux` | `Creneau` | **Les points pris ne dépassent jamais la capacité.** Pas de créneaux qui se chevauchent. |
| `commandes` | `Commande`, avec ses lignes et sa réservation | **Seuls les changements d'état prévus.** Prix figés au moment de la commande. |
| `paiements` | `Paiement`, `Remboursement` | Un paiement par commande. Un remboursement est toujours total. |
| `notifications` | `Email` | Un email par commande et par type. |

Deux paquets sans métier : `partage` (`CommerceId`, `Montant`, `Points`, erreurs) et `technique` (sécurité, erreurs HTTP, OpenAPI).

```mermaid
flowchart LR
  notifications --> commandes
  commandes --> catalogue
  commandes --> creneaux
  commandes --> paiements
  commandes --> boutiques
  catalogue --> boutiques
  creneaux --> boutiques
```

Aucune flèche ne revient en arrière. `paiements` ne connaît aucun autre module : il annonce un résultat par une interface que `commandes` implémente.

**Appel direct ou événement ?** Une seule question : *si l'autre échoue, dois-je échouer aussi ?* Oui (stock, place, argent) : appel d'une interface publique, même transaction. Non (email, écran en direct) : événement après la transaction.

## 2. L'arborescence

```
Guicheto/
├─ .github/workflows/
├─ docs/
├─ compose.yaml   .env.example   README.md
├─ frontend/                              plus tard
└─ backend/
   ├─ pom.xml   lombok.config
   └─ src/
      ├─ main/java/io/github/fiisnik/guicheto/
      │  ├─ GuichetoApplication.java
      │  ├─ partage/
      │  ├─ technique/        securite/  web/  openapi/
      │  ├─ boutiques/        domain/  application/  infrastructure/
      │  ├─ catalogue/        domain/  application/  infrastructure/
      │  ├─ creneaux/         domain/  application/  infrastructure/
      │  ├─ commandes/        domain/  application/  infrastructure/
      │  ├─ paiements/        domain/  application/  infrastructure/
      │  └─ notifications/    domain/  application/  infrastructure/
      ├─ main/resources/      application.yaml   db/migration/
      └─ test/java/io/github/fiisnik/guicheto/
         ├─ architecture/     couches, frontières entre modules
         ├─ parcours/         100 clients, séparation des commerces, bout en bout
         └─ (mêmes paquets que le code)
```

Un module en détail :

```
catalogue/
├─ ReservationProduits.java               public : ce que les autres modules peuvent appeler
├─ package-info.java                      dépendances permises
├─ domain/                                Java pur
│  ├─ Produit.java   ProduitId.java
│  ├─ Stock.java     Quantite.java
│  └─ StockInsuffisant.java   ProduitIntrouvable.java
├─ application/                           les cas d'usage
│  ├─ VoirVitrine.java   GererProduits.java   AjusterStock.java
│  ├─ ReserverProduits.java               implémente ReservationProduits
│  └─ port/   ProduitRepository.java   StockRepository.java
└─ infrastructure/
   ├─ web/            VitrineController, ProduitController, requêtes et réponses
   └─ persistence/    ProduitEntity, StockEntity, mapper, implémentation des ports
```

- Ce qui est posé directement dans `catalogue/` est public. Les trois sous-dossiers sont privés.
- `domain` ne connaît ni Spring ni JPA. `application` connaît seulement `@Service` et `@Transactional`.
- Un cas d'usage est une classe avec une méthode `executer`. Pas d'interface en double : une interface existe seulement quand elle sert à remplacer quelque chose.

## 3. La base de données

PostgreSQL 18, un schéma par module, onze tables avant l'étape 7. Toutes les tables d'un commerce ont un `tenant_id`.

```mermaid
erDiagram
  commerce ||--o{ compte_commercant : emploie
  commerce ||--o{ produit : vend
  commerce ||--o{ creneau : propose
  commerce ||--o{ compteur_commande : numerote
  produit ||--|| stock : a
  creneau ||--o{ commande : accueille
  commande ||--|{ ligne_commande : contient
  produit ||--o{ ligne_commande : "est commande"
  commande ||--o| paiement : "payee par"
  paiement ||--o{ remboursement : "rendu par"
```

| Table | Colonnes importantes | Garde-fous en base |
|---|---|---|
| `boutiques.commerce` | `slug`, `nom`, `fuseau`, couleurs, `horaires` (jsonb) | `slug` unique |
| `boutiques.compte_commercant` | `email`, `mot_de_passe` haché | `email` unique |
| `catalogue.produit` | `nom`, `prix_centimes`, `points`, `actif` | prix > 0 |
| `catalogue.stock` | `produit_id`, `disponible` | **`disponible >= 0`** |
| `creneaux.creneau` | `debut`, `fin`, `capacite_points`, `points_pris`, `ouvert` | **`points_pris` entre 0 et la capacité**, début unique |
| `commandes.commande` | `etat`, `cle_client`, `expire_a`, `creneau_id`, `points_total`, `total_centimes`, `jour_retrait`, `numero`, `jeton_suivi`, `jeton_retrait` | `cle_client`, `jeton_retrait` et numéro du jour uniques par commerce ; total ≥ 50 centimes |
| `commandes.ligne_commande` | produit, nom et prix **copiés**, `quantite` | quantité > 0 |
| `commandes.compteur_commande` | `jour`, `dernier` | un compteur par commerce et par jour |
| `paiements.paiement` | `statut`, `montant_centimes`, identifiants Stripe, `paye_a` | un paiement par commande |
| `paiements.remboursement` | `statut`, `stripe_refund_id`, `motif_echec` | un seul remboursement actif par paiement |

La onzième, `paiements.message_stripe`, garde l'identifiant des messages déjà traités. L'étape 7 ajoute `notifications.outbox`, puis `notifications.email` avec Kafka.

- **Clés étrangères avec le commerce** : `(tenant_id, produit_id)`. La base refuse une commande de la pâtisserie qui vise un plat du restaurant.
- **Identifiants** : UUID v7 créés par l'application. **Argent** : centimes. **Dates** : UTC, affichées dans le fuseau du commerce.
- **Entités JPA séparées du domaine**, reliées par un mapper écrit à la main. Une entité ne sort jamais de `infrastructure`.
- **Lombok** : `@Getter`, `@RequiredArgsConstructor`, constructeur protégé pour JPA. `@Data`, `@Setter` et `@Builder` font échouer la compilation, car ils contournent les règles.

## 4. Réserver, tout ou rien

```
PasserCommande, une seule transaction
 1. lire les produits, les prix et les points, sans verrou
 2. insérer la commande avec sa clé          un double clic s'arrête ici
 3. retirer chaque produit du stock, triés   refus si un seul manque
 4. prendre la place dans le créneau         refus si complet
 Un refus annule tout.
```

```sql
UPDATE catalogue.stock SET disponible = disponible - :quantite
 WHERE tenant_id = :commerce AND produit_id = :produit AND disponible >= :quantite;
```

- **Ordre des verrous, le même partout** : commande, stock trié, créneau, compteur, paiement. Deux ordres différents pourraient bloquer deux clients l'un contre l'autre.
- **Double clic** : le navigateur envoie une clé par panier. Même clé et même panier : on renvoie la commande existante. Même clé et panier différent : refus.
- **Règle assumée** : pour le stock et les créneaux, c'est PostgreSQL qui tranche, pas l'objet Java. Un objet en mémoire ne voit pas les 99 autres clients.

## 5. Expirer et payer

- **Avant de libérer** une commande dont la page de paiement est ouverte, on demande à Stripe de la fermer. Si le client a déjà payé, sa commande devient payée. Si Stripe ne répond pas, on libère après 5 minutes de plus.
- **Le stock est rendu une seule fois** : par la transaction qui quitte « En attente de paiement » vers « Expirée » ou « Annulée », ou « Payée » vers « Remboursement en cours ».
- **Stripe n'est jamais appelé pendant une transaction** : on enregistre, on appelle, puis on enregistre le résultat après avoir revérifié l'état.
- **Un message de Stripe est un signal** : on relit l'objet chez Stripe avant d'agir. Un délai dépassé n'est pas un échec.
- **Une vérification régulière** rattrape les messages perdus.
- **Le numéro de commande** est donné au paiement, par commerce et par jour. Un panier abandonné ne fait pas de trou.

## 6. Sécurité

- **Commerçant** : Spring Security, mot de passe haché, JWT de 12 heures. Le commerce vient du jeton, jamais de la requête.
- **Client** : pas de compte. Un lien secret pour suivre, un autre secret dans le QR code.
- **Tout ce qui n'est pas ouvert explicitement est refusé.**
- **Séparation des commerces** : le commerce est un paramètre obligatoire de chaque accès aux données, et une donnée d'un autre commerce répond « introuvable ». Les dépôts n'ont pas de `findById` sans commerce. Row-Level Security ajoute une protection dans la base à l'étape 7.
- **Deux rôles PostgreSQL** dès le début : un pour les migrations, un plus limité pour l'application.

## 7. Les cas d'usage, dans l'ordre

| Étape | Cas d'usage |
|---|---|
| 2 | `SeConnecter` |
| 3 | `ConsulterBoutique`, `VoirVitrine`, `GererProduits`, `AjusterStock`, `ReserverProduits` |
| 4 | `GererCreneaux`, `VoirCreneauxDisponibles`, `ReserverPlace`, `PasserCommande`, `SuivreCommande`, `AnnulerCommande`, `ExpirerCommandes` |
| 5 | `OuvrirPaiementCommande`, `RecevoirMessageStripe`, `EnregistrerResultatPaiement`, `DemanderRemboursement`, `EnvoyerRemboursements`, `VerifierEcarts` |
| 6 | `ListerCommandes`, `PreparerCommande`, `RemettreCommande`, `RembourserCommande`, `SuivreEnDirect` |
| 7a | `EnvoyerEmails`, `EmailsEnEchec`, Row-Level Security |
| 7b | Kafka |

## 8. Tests et qualité

- **JUnit** sur le domaine, **Mockito** sur les cas d'usage, **Testcontainers** pour ce que la base décide.
- **ArchUnit** vérifie les couches. **Spring Modulith** vérifie les frontières entre modules, et ne sert qu'à ça.
- **Spotless** : même mise en forme partout. **PMD** : mauvaises pratiques et méthodes trop complexes. **SpotBugs** : vrais bugs trouvés dans le code compilé.
- **GitHub Actions** lance exactement la même commande qu'en local : mise en forme, compilation, tests, PMD, SpotBugs.

## 9. Ce qu'on accepte de perdre

| Choix | Ce qu'on perd |
|---|---|
| Une transaction qui traverse trois modules | Les modules ne sont pas totalement indépendants. En faire des microservices demanderait de réécrire ce passage. |
| Clés étrangères entre modules | Un test doit créer plus de lignes. |
| Un seul module Maven | Les frontières sont vérifiées par un test, pas par la compilation. |
| Mappers à la main | Plus de code à taper, mais rien de caché. |
| Page de paiement hébergée par Stripe | On ne maîtrise pas son design. Aucune carte ne passe chez nous. |
