# 001. Une seule application, découpée en modules

**Problème.** Le projet a plusieurs domaines (catalogue, créneaux, commandes, paiements) et une seule personne pour le construire.

**Options.** Des microservices, un monolithe en couches, ou un monolithe découpé en modules.

**Choix.** Un monolithe modulaire. Chaque module a ses trois couches et ne montre aux autres que ce qui est à sa racine. Des tests vérifient ces frontières.

**Ce qu'on perd.** Un module ne peut pas être déployé ou agrandi seul. La frontière est vérifiée par un test, pas par le réseau ni par la compilation.
