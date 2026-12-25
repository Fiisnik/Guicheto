# 003. Tables partagées, commerce obligatoire

**Problème.** Plusieurs commerces partagent l'application. Aucun ne doit voir les données d'un autre.

**Options.** Une base par commerce, un schéma par commerce, ou des tables partagées avec `tenant_id`.

**Choix.** Des tables partagées. Le commerce est un paramètre obligatoire de chaque accès aux données, et les clés étrangères contiennent le commerce. PostgreSQL Row-Level Security viendra en protection supplémentaire.

**Ce qu'on perd.** L'isolation dépend du code tant que Row-Level Security n'est pas en place. Des tests essaient donc chaque adresse avec le compte d'un autre commerce.
