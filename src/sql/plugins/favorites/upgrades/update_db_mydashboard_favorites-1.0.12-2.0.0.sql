-- liquibase formatted sql
-- changeset favorites:update_db_mydashboard_favorites-1.0.12-2.0.0.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT COUNT(pictogramme) FROM mydashboard_favorites_favorite WHERE 1 = 0
--
-- The v7 create_db (1.0.6 to 1.0.12) never created the pictogramme and description columns (only the upgrade
-- 1.0.5-1.0.6 did): a database installed from it lacks them. Added only when missing.
--
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN pictogramme long varchar NULL;

-- changeset favorites:update_db_mydashboard_favorites-1.0.12-2.0.0.sql-rev1.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT COUNT(description) FROM mydashboard_favorites_favorite WHERE 1 = 0
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN description long varchar NULL;
