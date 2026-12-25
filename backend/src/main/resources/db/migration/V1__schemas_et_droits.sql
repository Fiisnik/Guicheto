CREATE SCHEMA boutiques;
CREATE SCHEMA catalogue;
CREATE SCHEMA creneaux;
CREATE SCHEMA commandes;
CREATE SCHEMA paiements;
CREATE SCHEMA notifications;

GRANT USAGE ON SCHEMA boutiques, catalogue, creneaux, commandes, paiements, notifications TO guicheto_app;

-- Vaut pour les tables créées plus tard par le rôle qui lance les migrations.
ALTER DEFAULT PRIVILEGES IN SCHEMA boutiques, catalogue, creneaux, commandes, paiements, notifications
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO guicheto_app;
