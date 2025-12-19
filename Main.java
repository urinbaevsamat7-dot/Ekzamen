package com.example.dbfactory;

import java.util.*;

public class Main {

    enum DatabaseType {
        MYSQL, POSTGRESQL, ORACLE, SQLSERVER
    }

    static final class ConnectionConfig {
        private final String url;
        private final String username;
        private final String password;

        public ConnectionConfig(String url, String username, String password) {
            this.url = url;
            this.username = username;
            this.password = password;
        }

        public String url() { return url; }
        public String username() { return username; }
        public String password() { return password; }
    }

    interface IDatabaseConnection {
        void open();
        void close();
        boolean isOpen();
        ConnectionConfig getConfig();
        String getDbName();
    }

    interface IDatabaseCommand {
        List<Map<String, Object>> executeSelect(String sql);
        int executeInsert(String sql);
        int executeUpdate(String sql);
        int executeDelete(String sql);
    }

    interface IDatabaseTransaction {
        void begin();
        void commit();
        void rollback();
        boolean isActive();
    }

    interface IDatabaseFactory {
        IDatabaseConnection createConnection(ConnectionConfig config);
        IDatabaseCommand createCommand(IDatabaseConnection connection);
        IDatabaseTransaction createTransaction(IDatabaseConnection connection);
        String getDbName();
    }

    static abstract class BaseConnection implements IDatabaseConnection {
        private final ConnectionConfig config;
        private boolean open;

        protected BaseConnection(ConnectionConfig config) {
            this.config = config;
        }

        @Override
        public void open() {
            if (!open) {
                open = true;
                System.out.println("[" + getDbName() + "] CONNECT -> " + config.url() + " as " + config.username());
            }
        }

        @Override
        public void close() {
            if (open) {
                open = false;
                System.out.println("[" + getDbName() + "] DISCONNECT");
            }
        }

        @Override
        public boolean isOpen() {
            return open;
        }

        @Override
        public ConnectionConfig getConfig() {
            return config;
        }
    }

    static abstract class BaseCommand implements IDatabaseCommand {
        protected final IDatabaseConnection connection;

        protected BaseCommand(IDatabaseConnection connection) {
            this.connection = connection;
        }

        protected void requireOpen() {
            if (connection == null || !connection.isOpen()) {
                throw new IllegalStateException("Connection is not open for " + (connection == null ? "UNKNOWN" : connection.getDbName()));
            }
        }

        @Override
        public List<Map<String, Object>> executeSelect(String sql) {
            requireOpen();
            System.out.println("[" + connection.getDbName() + "] SELECT: " + sql);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("demo_col", "demo_value");
            return List.of(row);
        }

        @Override
        public int executeInsert(String sql) {
            requireOpen();
            System.out.println("[" + connection.getDbName() + "] INSERT: " + sql);
            return 1;
        }

        @Override
        public int executeUpdate(String sql) {
            requireOpen();
            System.out.println("[" + connection.getDbName() + "] UPDATE: " + sql);
            return 1;
        }

        @Override
        public int executeDelete(String sql) {
            requireOpen();
            System.out.println("[" + connection.getDbName() + "] DELETE: " + sql);
            return 1;
        }
    }

    static abstract class BaseTransaction implements IDatabaseTransaction {
        protected final IDatabaseConnection connection;
        private boolean active;

        protected BaseTransaction(IDatabaseConnection connection) {
            this.connection = connection;
        }

        protected void requireOpen() {
            if (connection == null || !connection.isOpen()) {
                throw new IllegalStateException("Connection is not open for transaction");
            }
        }

        @Override
        public void begin() {
            requireOpen();
            if (!active) {
                active = true;
                System.out.println("[" + connection.getDbName() + "] TX BEGIN");
            }
        }

        @Override
        public void commit() {
            requireOpen();
            if (active) {
                active = false;
                System.out.println("[" + connection.getDbName() + "] TX COMMIT");
            }
        }

        @Override
        public void rollback() {
            requireOpen();
            if (active) {
                active = false;
                System.out.println("[" + connection.getDbName() + "] TX ROLLBACK");
            }
        }

        @Override
        public boolean isActive() {
            return active;
        }
    }

    static final class MySQLConnection extends BaseConnection {
        public MySQLConnection(ConnectionConfig config) { super(config); }
        @Override public String getDbName() { return "MySQL"; }
    }

    static final class MySQLCommand extends BaseCommand {
        public MySQLCommand(IDatabaseConnection connection) { super(connection); }
    }

    static final class MySQLTransaction extends BaseTransaction {
        public MySQLTransaction(IDatabaseConnection connection) { super(connection); }
    }

    static final class MySQLFactory implements IDatabaseFactory {
        @Override public IDatabaseConnection createConnection(ConnectionConfig config) { return new MySQLConnection(config); }
        @Override public IDatabaseCommand createCommand(IDatabaseConnection connection) { return new MySQLCommand(connection); }
        @Override public IDatabaseTransaction createTransaction(IDatabaseConnection connection) { return new MySQLTransaction(connection); }
        @Override public String getDbName() { return "MySQL"; }
    }

    static final class PostgreSQLConnection extends BaseConnection {
        public PostgreSQLConnection(ConnectionConfig config) { super(config); }
        @Override public String getDbName() { return "PostgreSQL"; }
    }

    static final class PostgreSQLCommand extends BaseCommand {
        public PostgreSQLCommand(IDatabaseConnection connection) { super(connection); }
    }

    static final class PostgreSQLTransaction extends BaseTransaction {
        public PostgreSQLTransaction(IDatabaseConnection connection) { super(connection); }
    }

    static final class PostgreSQLFactory implements IDatabaseFactory {
        @Override public IDatabaseConnection createConnection(ConnectionConfig config) { return new PostgreSQLConnection(config); }
        @Override public IDatabaseCommand createCommand(IDatabaseConnection connection) { return new PostgreSQLCommand(connection); }
        @Override public IDatabaseTransaction createTransaction(IDatabaseConnection connection) { return new PostgreSQLTransaction(connection); }
        @Override public String getDbName() { return "PostgreSQL"; }
    }

    static final class OracleConnection extends BaseConnection {
        public OracleConnection(ConnectionConfig config) { super(config); }
        @Override public String getDbName() { return "Oracle"; }
    }

    static final class OracleCommand extends BaseCommand {
        public OracleCommand(IDatabaseConnection connection) { super(connection); }
    }

    static final class OracleTransaction extends BaseTransaction {
        public OracleTransaction(IDatabaseConnection connection) { super(connection); }
    }

    static final class OracleFactory implements IDatabaseFactory {
        @Override public IDatabaseConnection createConnection(ConnectionConfig config) { return new OracleConnection(config); }
        @Override public IDatabaseCommand createCommand(IDatabaseConnection connection) { return new OracleCommand(connection); }
        @Override public IDatabaseTransaction createTransaction(IDatabaseConnection connection) { return new OracleTransaction(connection); }
        @Override public String getDbName() { return "Oracle"; }
    }

    static final class SQLServerConnection extends BaseConnection {
        public SQLServerConnection(ConnectionConfig config) { super(config); }
        @Override public String getDbName() { return "SQL Server"; }
    }

    static final class SQLServerCommand extends BaseCommand {
        public SQLServerCommand(IDatabaseConnection connection) { super(connection); }
    }

    static final class SQLServerTransaction extends BaseTransaction {
        public SQLServerTransaction(IDatabaseConnection connection) { super(connection); }
    }

    static final class SQLServerFactory implements IDatabaseFactory {
        @Override public IDatabaseConnection createConnection(ConnectionConfig config) { return new SQLServerConnection(config); }
        @Override public IDatabaseCommand createCommand(IDatabaseConnection connection) { return new SQLServerCommand(connection); }
        @Override public IDatabaseTransaction createTransaction(IDatabaseConnection connection) { return new SQLServerTransaction(connection); }
        @Override public String getDbName() { return "SQL Server"; }
    }

    static final class DatabaseFactoryProvider {
        public static IDatabaseFactory getFactory(DatabaseType type) {
            return switch (type) {
                case MYSQL -> new MySQLFactory();
                case POSTGRESQL -> new PostgreSQLFactory();
                case ORACLE -> new OracleFactory();
                case SQLSERVER -> new SQLServerFactory();
            };
        }
    }

    public static void main(String[] args) {
        DatabaseType type = DatabaseType.POSTGRESQL;

        IDatabaseFactory factory = DatabaseFactoryProvider.getFactory(type);

        ConnectionConfig cfg = new ConnectionConfig(
                "jdbc:postgresql://localhost:5432/demo",
                "demo_user",
                "demo_pass"
        );

        IDatabaseConnection conn = factory.createConnection(cfg);
        IDatabaseCommand cmd = factory.createCommand(conn);
        IDatabaseTransaction tx = factory.createTransaction(conn);

        conn.open();
        tx.begin();

        cmd.executeInsert("INSERT INTO users(name) VALUES('Alice')");
        List<Map<String, Object>> rows = cmd.executeSelect("SELECT * FROM users");

        System.out.println("Rows: " + rows);

        tx.commit();
        conn.close();
    }
}
