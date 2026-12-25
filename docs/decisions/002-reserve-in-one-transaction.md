# 002. Réserver dans une seule transaction

**Problème.** Réserver doit bloquer les produits et la place du créneau, ou rien du tout, même avec 100 clients en même temps.

**Options.** Une transaction locale qui traverse trois modules, ou une suite d'événements avec des annulations en cas d'échec (saga).

**Choix.** Une transaction locale. Le stock est retiré par une mise à jour SQL qui ne passe que s'il en reste assez. Les verrous sont toujours pris dans le même ordre.

**Ce qu'on perd.** Les trois modules sont liés par cette transaction. En sortir un en microservice demanderait de réécrire ce passage. Pour le stock, c'est PostgreSQL qui tranche, pas l'objet Java.
