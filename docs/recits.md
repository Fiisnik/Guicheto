# Récits

Chaque critère d'acceptation deviendra un test. Les récits des étapes suivantes seront ajoutés au début de chaque étape.

## Étape 2 : squelette et sécurité

### 1. Se connecter

En tant que commerçant, je veux me connecter, pour gérer mon commerce.

- Un mauvais mot de passe est refusé, sans dire lequel des deux champs est faux.
- Une page de gestion demandée sans connexion est refusée.
- Le jeton reçu contient le commerce, décidé par le serveur.

## Étape 3 : boutiques, catalogue et stock

### 2. Voir une boutique

En tant que client, je veux voir les produits d'un commerce, pour choisir.

- La pâtisserie n'affiche que ses produits, avec son logo et ses couleurs.
- Un produit épuisé reste visible, mais on ne peut pas l'ajouter au panier.

### 3. Réserver

En tant que client, je veux que mes produits soient bloqués pendant que je paie, pour ne pas les perdre.

- 10 disponibles, j'en réserve 2 : il en reste 8.
- Si un seul produit du panier manque, rien n'est réservé et le produit manquant est indiqué.
- Une quantité nulle ou négative est refusée.

### 4. Les derniers produits

En tant que commerçant, je veux ne jamais vendre plus que mon stock, pour ne décevoir personne.

- 100 clients demandent chacun 1 des 10 derniers gâteaux au même moment : 10 réservations, 90 refus.
- Le disponible finit à 0, jamais en dessous, vérifié sur un vrai PostgreSQL.
- Aucune réservation n'est enregistrée deux fois.

### 5. Rester chez soi

En tant que commerçant, je veux ne voir que mon commerce, pour que mes données restent privées.

- Le restaurant demande un produit de la pâtisserie par l'API : réponse « introuvable ».
- Il ne peut ni le modifier ni le supprimer.

## Étape 4 : créneaux et commandes

### 6. Libérer

En tant que commerçant, je veux que les réservations non payées soient libérées, pour revendre les produits.

- Une réservation expire après 10 minutes. Ce délai est réglable.
- Après l'expiration, les produits redeviennent disponibles, une seule fois.
