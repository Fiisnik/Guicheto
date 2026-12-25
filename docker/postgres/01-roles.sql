-- Run once by the postgres image, when the volume is created.
\getenv owner_password GUICHETO_OWNER_PASSWORD
\getenv app_password GUICHETO_APP_PASSWORD

CREATE ROLE guicheto_owner LOGIN PASSWORD :'owner_password';
CREATE ROLE guicheto_app LOGIN PASSWORD :'app_password';

ALTER DATABASE :"DBNAME" OWNER TO guicheto_owner;

-- By default, PostgreSQL lets everyone create temporary tables.
REVOKE ALL ON DATABASE :"DBNAME" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"DBNAME" TO guicheto_app;
