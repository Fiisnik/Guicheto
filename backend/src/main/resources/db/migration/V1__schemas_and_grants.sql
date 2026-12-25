CREATE SCHEMA shops;
CREATE SCHEMA catalog;
CREATE SCHEMA slots;
CREATE SCHEMA orders;
CREATE SCHEMA payments;
CREATE SCHEMA notifications;

GRANT USAGE ON SCHEMA shops, catalog, slots, orders, payments, notifications TO guicheto_app;

-- Also covers the tables created later by the role that runs the migrations.
ALTER DEFAULT PRIVILEGES IN SCHEMA shops, catalog, slots, orders, payments, notifications
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO guicheto_app;
