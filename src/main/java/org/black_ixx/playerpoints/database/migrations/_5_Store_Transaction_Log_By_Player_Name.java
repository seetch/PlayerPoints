package org.black_ixx.playerpoints.database.migrations;

import dev.rosewood.rosegarden.database.DataMigration;
import dev.rosewood.rosegarden.database.DatabaseConnector;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class _5_Store_Transaction_Log_By_Player_Name extends DataMigration {

    public _5_Store_Transaction_Log_By_Player_Name() {
        super(5);
    }

    @Override
    public void migrate(DatabaseConnector connector, Connection connection, String tablePrefix) throws SQLException {
        String transactionLogTable = tablePrefix + "transaction_log";
        String usernameCacheTable = tablePrefix + "username_cache";
        String pointsTable = tablePrefix + "points";

        try (Statement statement = connection.createStatement()) {
            statement.addBatch("UPDATE " + transactionLogTable + " SET receiver = COALESCE(" +
                    "(SELECT username FROM " + usernameCacheTable + " WHERE uuid = " + transactionLogTable + ".receiver), " +
                    "(SELECT MAX(player_name) FROM " + pointsTable + " WHERE uuid = " + transactionLogTable + ".receiver), " +
                    "receiver" +
                    ") WHERE receiver IS NOT NULL");
            statement.addBatch("UPDATE " + transactionLogTable + " SET source = COALESCE(" +
                    "(SELECT username FROM " + usernameCacheTable + " WHERE uuid = " + transactionLogTable + ".source), " +
                    "(SELECT MAX(player_name) FROM " + pointsTable + " WHERE uuid = " + transactionLogTable + ".source), " +
                    "source" +
                    ") WHERE source IS NOT NULL");
            statement.addBatch("UPDATE " + transactionLogTable + " SET source = 'Console' " +
                    "WHERE source = '00000000-0000-0000-0000-000000000000'");
            statement.executeBatch();
        }
    }

}
