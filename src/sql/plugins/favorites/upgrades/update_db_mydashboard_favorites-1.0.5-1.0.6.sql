-- liquibase formatted sql
-- changeset favorites:update_db_mydashboard_favorites-1.0.5-1.0.6.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = database() AND table_name = 'mydashboard_favorites_favorite' AND column_name = 'pictogramme'
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN pictogramme long varchar NULL;

-- changeset favorites:update_db_mydashboard_favorites-1.0.5-1.0.6.sql-rev1.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = database() AND table_name = 'mydashboard_favorites_favorite' AND column_name = 'description'
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN description long varchar NULL;

-- changeset favorites:update_db_mydashboard_favorites-1.0.5-1.0.6.sql-rev2.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = database() AND table_name = 'mydashboard_favorites_favorite' AND column_name = 'category_code'
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN category_code varchar(55) NULL;

-- changeset favorites:update_db_mydashboard_favorites-1.0.5-1.0.6.sql-rev3.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = database() AND table_name = 'mydashboard_favorites_category'
CREATE TABLE mydashboard_favorites_category (
id_category int NOT NULL,
name varchar(255) default '' NOT NULL,
code varchar(55) default '' NOT NULL,
is_default SMALLINT default 0 NOT NULL,
PRIMARY KEY (id_category),
UNIQUE (code)
);
