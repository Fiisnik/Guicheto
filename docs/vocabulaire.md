# Vocabulaire

Les mêmes mots partout : dans les discussions, les écrans, le code et la base. Si un mot change ici, il change aussi dans le code.

## Les mots du métier

| Mot | Dans le code | Sens |
|---|---|---|
| Commerce | `Commerce` | Une boutique de la plateforme. En base, son identifiant est `tenant_id`. |
| Client | `Client` | La personne qui commande, sans compte. Elle suit sa commande avec un lien secret. |
| Commerçant | `Commercant` | La personne qui gère un commerce, avec un compte. |
| Produit | `Produit` | Ce qui est vendu, avec un prix et un coût en points. |
| Disponible | `disponible` | Ce qu'on peut encore vendre, réservations déjà retirées. Jamais négatif. |
| Panier | `Panier` | Brouillon du client. Il ne bloque rien. |
| Réservation | `Reservation` | Produits et place dans un créneau, bloqués le temps de payer. |
| Expiration | `Expiration` | Fin d'une réservation non payée. Tout redevient disponible, une seule fois. |
| Créneau | `Creneau` | Période de retrait, par exemple de 12 h à 12 h 15. |
| Point | `Point` | Mesure de l'effort de préparation d'un produit. |
| Capacité | `Capacite` | Nombre maximum de points dans un créneau. |
| Commande | `Commande` | Ce que le client a validé, avec son état. |
| Paiement tardif | `PaiementTardif` | Paiement reçu après l'expiration ou l'annulation. Il est remboursé. |
| Remboursement | `Remboursement` | Retour de la totalité du paiement, jamais d'une partie. |
| Retrait | `Retrait` | Remise de la commande au client, après lecture du QR code. |

À ne pas confondre : le **panier** est une envie, la **réservation** est une promesse de quelques minutes, la **commande payée** est un engagement.

## Les états d'une commande

| État | Dans le code | Peut devenir |
|---|---|---|
| En attente de paiement | `EN_ATTENTE_DE_PAIEMENT` | Payée, Expirée, Annulée |
| Payée | `PAYEE` | En préparation, Remboursement en cours |
| En préparation | `EN_PREPARATION` | Prête, Remboursement en cours |
| Prête | `PRETE` | Retirée, Non retirée |
| Retirée | `RETIREE` | rien, c'est fini |
| Non retirée | `NON_RETIREE` | rien, sans remboursement automatique |
| Expirée | `EXPIREE` | Remboursement en cours, si un paiement tardif arrive |
| Annulée | `ANNULEE` | Remboursement en cours, si un paiement tardif arrive |
| Remboursement en cours | `REMBOURSEMENT_EN_COURS` | Remboursée, Remboursement échoué |
| Remboursement échoué | `REMBOURSEMENT_ECHOUE` | Remboursement en cours, par une nouvelle tentative |
| Remboursée | `REMBOURSEE` | Remboursement échoué, seulement si Stripe l'annonce après coup |

Tout autre changement est refusé.

- Une commande devient « Non retirée » quand le commerçant le décide.
- Au début d'un remboursement, le stock et la place sont rendus si la commande était « Payée ». Si la préparation a commencé, ils ne le sont pas.

## Les événements

| Événement | Quand | Qui réagit |
|---|---|---|
| `CommandePayee` | Le paiement est confirmé | Écran du commerçant, email de confirmation |
| `CommandePrete` | Le commerçant a fini de préparer | Suivi du client, email |
| `CommandeRemboursee` | Le remboursement est confirmé | Écran du commerçant, email |
