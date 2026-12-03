-- liquibase formatted sql
-- changeset favorites:update_db_mydashboard_favorites-1.0.2-1.0.3.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = database() AND table_name = 'mydashboard_favorites_favorite' AND column_name = 'is_default'
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN is_default SMALLINT default 0 NOT NULL;
