package com.bridgelabz.util;

import com.bridgelabz.exception.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * UC16 – ConnectionPool
 *
 * Thread-safe pool of JDBC connections.  Connections are created eagerly
 * at startup and returned to the pool after use.  Callers must always
 * call {@link #releaseConnection(Connection)} in a finally block.
 *
 * Configuration is read from {@link ApplicationConfig}.
 */
public class ConnectionPool {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);

    // Singleton
    private static ConnectionPool instance;

    private final ApplicationConfig config;
    private final BlockingQueue<Connection> pool;
    private final List<Connection> allConnections;
    private final int poolSize;
    private final long timeoutMs;

    // ----------------------------------------------------------------
    // Constructor
    // ----------------------------------------------------------------
    private ConnectionPool(ApplicationConfig config) {
        this.config = config;
        this.poolSize = config.getPoolSize();
        this.timeoutMs = config.getPoolTimeout();
        this.pool = new ArrayBlockingQueue<>(poolSize);
        this.allConnections = new ArrayList<>(poolSize);

        logger.info("Initialising ConnectionPool – size={}, url={}",
                poolSize, config.getDbUrl());

        loadDriver();
        initConnections();

        logger.info("ConnectionPool ready – {} connections available.", pool.size());
    }

    // ----------------------------------------------------------------
    // Singleton accessor
    // ----------------------------------------------------------------
    public static synchronized ConnectionPool getInstance() {
        if (instance == null) {
            instance = new ConnectionPool(ApplicationConfig.getInstance());
        }
        return instance;
    }

    /** Package-private constructor for unit tests with a custom config. */
    static synchronized ConnectionPool getInstance(ApplicationConfig config) {
        if (instance == null) {
            instance = new ConnectionPool(config);
        }
        return instance;
    }

    /** Resets the singleton – used only in tests. */
    public static synchronized void reset() {
        if (instance != null) {
            instance.shutdown();
            instance = null;
        }
    }

    // ----------------------------------------------------------------
    // Public API
    // ----------------------------------------------------------------

    /**
     * Acquires a connection from the pool.
     * Blocks up to the configured timeout; throws {@link DatabaseException}
     * if no connection becomes available in time.
     */
    public Connection getConnection() {
        try {
            Connection conn = pool.poll(timeoutMs, TimeUnit.MILLISECONDS);
            if (conn == null) {
                throw new DatabaseException(
                        "Connection pool exhausted – no connection available within "
                        + timeoutMs + " ms.");
            }
            // Validate connection; replace if stale
            if (!isValid(conn)) {
                logger.warn("Stale connection detected – replacing.");
                conn = createConnection();
            }
            logger.debug("Connection acquired – {} remaining in pool.", pool.size());
            return conn;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DatabaseException("Interrupted while waiting for a connection.", e);
        }
    }

    /**
     * Returns a connection to the pool.
     * If the pool is already full the connection is closed instead.
     */
    public void releaseConnection(Connection conn) {
        if (conn == null) return;
        try {
            if (!conn.isClosed()) {
                if (!pool.offer(conn)) {
                    // Pool is full – close the surplus connection
                    conn.close();
                    logger.debug("Pool full – surplus connection closed.");
                } else {
                    logger.debug("Connection released – {} available.", pool.size());
                }
            }
        } catch (SQLException e) {
            logger.error("Error releasing connection: {}", e.getMessage());
        }
    }

    /**
     * Returns a snapshot of pool statistics.
     * Format: "available=N, total=N"
     */
    public String getStatistics() {
        return String.format("available=%d, total=%d", pool.size(), poolSize);
    }

    /** Closes all connections and shuts down the pool. */
    public void shutdown() {
        logger.info("Shutting down ConnectionPool.");
        for (Connection conn : allConnections) {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                logger.error("Error closing connection during shutdown: {}", e.getMessage());
            }
        }
        pool.clear();
        allConnections.clear();
        logger.info("ConnectionPool shut down.");
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private void loadDriver() {
        try {
            Class.forName(config.getDbDriver());
            logger.debug("JDBC driver loaded: {}", config.getDbDriver());
        } catch (ClassNotFoundException e) {
            throw new DatabaseException(
                    "JDBC driver not found: " + config.getDbDriver(), e);
        }
    }

    private void initConnections() {
        for (int i = 0; i < poolSize; i++) {
            try {
                Connection conn = createConnection();
                pool.offer(conn);
                allConnections.add(conn);
            } catch (Exception e) {
                logger.error("Failed to create connection #{}: {}", i, e.getMessage());
                throw new DatabaseException("Failed to initialise connection pool.", e);
            }
        }
    }

    private Connection createConnection() {
        try {
            return DriverManager.getConnection(
                    config.getDbUrl(),
                    config.getDbUsername(),
                    config.getDbPassword());
        } catch (SQLException e) {
            throw new DatabaseException("Cannot create database connection: " + e.getMessage(), e);
        }
    }

    private boolean isValid(Connection conn) {
        try {
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
