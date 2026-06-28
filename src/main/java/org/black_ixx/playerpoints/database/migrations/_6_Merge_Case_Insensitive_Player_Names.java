package org.black_ixx.playerpoints.database.migrations;

import dev.rosewood.rosegarden.database.DataMigration;
import dev.rosewood.rosegarden.database.DatabaseConnector;
import dev.rosewood.rosegarden.database.MySQLConnector;
import dev.rosewood.rosegarden.database.SQLiteConnector;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class _6_Merge_Case_Insensitive_Player_Names extends DataMigration {

    public _6_Merge_Case_Insensitive_Player_Names() {
        super(6);
    }

    @Override
    public void migrate(DatabaseConnector connector, Connection connection, String tablePrefix) throws SQLException {
        String pointsTable = tablePrefix + "points";
        String usernameCacheTable = tablePrefix + "username_cache";
        String temporaryTable = tablePrefix + "points_case_migration";
        String autoIncrement = connector instanceof MySQLConnector ? " AUTO_INCREMENT" : "";

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE " + temporaryTable + " (" +
                    "id INTEGER PRIMARY KEY" + autoIncrement + ", " +
                    "player_name VARCHAR(36) NOT NULL, " +
                    "uuid VARCHAR(36) NULL, " +
                    "points INTEGER NOT NULL, " +
                    "UNIQUE (player_name)" +
                    ")");
        }

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO " + temporaryTable + " (player_name, uuid, points) " +
                    "SELECT COALESCE(" +
                    "(SELECT MAX(c.username) FROM " + usernameCacheTable + " c WHERE LOWER(c.username) = migrated_points.normalized_name), " +
                    "MAX(player_name)" +
                    ") AS player_name, MAX(uuid), SUM(points) " +
                    "FROM (" +
                    "SELECT LOWER(player_name) AS normalized_name, player_name, uuid, points FROM " + pointsTable +
                    ") migrated_points GROUP BY normalized_name");
        }

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP TABLE " + pointsTable);
        }

        try (Statement statement = connection.createStatement()) {
            if (connector instanceof SQLiteConnector) {
                statement.executeUpdate("ALTER TABLE " + temporaryTable + " RENAME TO " + pointsTable);
            } else {
                statement.executeUpdate("RENAME TABLE " + temporaryTable + " TO " + pointsTable);
            }
        }
    }

}
