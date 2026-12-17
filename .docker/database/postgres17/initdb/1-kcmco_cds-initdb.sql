-- 1-initdb.sql: executed by official Postgres entrypoint on first init
-- Creates kcmco_cds db and enables PostGIS
-- App connects as postgres (superuser), no separate role needed

-- 1) Create database if it doesn't exist
SELECT 'CREATE DATABASE kcmco_cds ENCODING ''UTF8'' OWNER postgres'
  WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'kcmco_cds')\gexec

-- 2) Connect to the new database and enable PostGIS
\connect kcmco_cds
CREATE EXTENSION IF NOT EXISTS postgis;
