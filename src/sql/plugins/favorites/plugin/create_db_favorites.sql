-- liquibase formatted sql
-- changeset favorites:create_db_favorites.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM mydashboard_favorites_favorite WHERE 1 = 0
--
-- Structure for table mydashboard_favorites_favorite
--

DROP TABLE IF EXISTS mydashboard_favorites_favorite;
CREATE TABLE mydashboard_favorites_favorite (
id_favorite int NOT NULL,
label varchar(255) default '' NOT NULL,
url varchar(255) default '' NOT NULL,
is_activated SMALLINT NOT NULL,
provider_name varchar(255) default '',
id_remote varchar(255) NULL, 
is_default SMALLINT default 0 NOT NULL,
pictogramme long varchar NULL,
description long varchar NULL,
category_code varchar(55) default NULL,
PRIMARY KEY (id_favorite)
);

-- changeset favorites:create_db_favorites.sql-rev1.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM mydashboard_favorites_category WHERE 1 = 0
--
-- Structure for table mydashboard_favorites_category
--

DROP TABLE IF EXISTS mydashboard_favorites_category;
CREATE TABLE mydashboard_favorites_category (
id_category int NOT NULL,
name varchar(255) default '' NOT NULL,
code varchar(55) default '' NOT NULL,
is_default SMALLINT default 0 NOT NULL,
PRIMARY KEY (id_category),
UNIQUE (code)
);

-- changeset favorites:create_db_favorites.sql-rev2.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT COUNT(pictogramme) FROM mydashboard_favorites_favorite WHERE 1 = 0
--
-- A database installed by the v7 create_db (1.0.6 to 1.0.12) has no pictogramme column: the v7 start of
-- plugin-liquibase records no version for this module (v7 SQL without Liquibase header), the takeover installs it
-- as new, the CREATE above is marked ran on the existing table, and this adds the missing column.
--
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN pictogramme long varchar NULL;

-- changeset favorites:create_db_favorites.sql-rev3.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:1 SELECT COUNT(description) FROM mydashboard_favorites_favorite WHERE 1 = 0
ALTER TABLE mydashboard_favorites_favorite ADD COLUMN description long varchar NULL;
