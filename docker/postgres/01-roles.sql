-- Lancé une seule fois par l'image postgres, à la création du volume.
\getenv mot_de_passe_proprietaire GUICHETO_PROPRIETAIRE_MOT_DE_PASSE
\getenv mot_de_passe_app GUICHETO_APP_MOT_DE_PASSE

CREATE ROLE guicheto_proprietaire LOGIN PASSWORD :'mot_de_passe_proprietaire';
CREATE ROLE guicheto_app LOGIN PASSWORD :'mot_de_passe_app';

ALTER DATABASE :"DBNAME" OWNER TO guicheto_proprietaire;

-- Par défaut, PostgreSQL laisse tout le monde créer des tables temporaires.
REVOKE ALL ON DATABASE :"DBNAME" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"DBNAME" TO guicheto_app;
