package com.bridgelabz.repository;

import com.bridgelabz.exception.DatabaseException;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.util.ApplicationConfig;
import com.bridgelabz.util.ConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * UC16 – QuantityMeasurementDatabaseRepository
 *
 * JDBC-backed implementation of {@link IQuantityMeasurementRepository}.
 * Uses a {@link ConnectionPool} for efficient connection management and
 * parameterised {@link PreparedStatement}s to prevent SQL injection.
 *
 * The database schema is initialised automatically on first use when
 * {@code db.schema.auto=true} in {@code application.properties}.
 */
public class QuantityMeasurementDatabaseRepository implements IQuantityMeasurementRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementDatabaseRepository.class);

    // SQL statements
    private static final String SQL_INSERT =
            "INSERT INTO quantity_measurement_entity " +
            "(result_value, operation, measurement_type, is_error, error_message, created_at) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_SELECT_ALL =
            "SELECT id, result_value, operation, measurement_type, " +
            "is_error, error_message, created_at " +
            "FROM quantity_measurement_entity ORDER BY id";

    private static final String SQL_SELECT_BY_OPERATION =
            "SELECT id, result_value, operation, measurement_type, " +
            "is_error, error_message, created_at " +
            "FROM quantity_measurement_entity WHERE UPPER(operation) = UPPER(?) ORDER BY id";

    private static final String SQL_SELECT_BY_TYPE =
            "SELECT id, result_value, operation, measurement_type, " +
            "is_error, error_message, created_at " +
            "FROM quantity_measurement_entity WHERE UPPER(measurement_type) = UPPER(?) ORDER BY id";

    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM quantity_measurement_entity";

    private static final String SQL_DELETE_ALL =
            "DELETE FROM quantity_measurement_entity";

    // Schema DDL (H2 / MySQL / PostgreSQL compatible)
    private static final String DDL_CREATE_MAIN_TABLE =
            "CREATE TABLE IF NOT EXISTS quantity_measurement_entity (" +
            "  id               BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  result_value     DOUBLE        NOT NULL," +
            "  operation        VARCHAR(50)," +
            "  measurement_type VARCHAR(50)," +
            "  is_error         BOOLEAN       NOT NULL DEFAULT FALSE," +
            "  error_message    VARCHAR(500)," +
            "  created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP" +
            ")";

    private static final String DDL_CREATE_HISTORY_TABLE =
            "CREATE TABLE IF NOT EXISTS quantity_measurement_history (" +
            "  id               BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  entity_id        BIGINT        NOT NULL," +
            "  action           VARCHAR(20)   NOT NULL," +
            "  result_value     DOUBLE," +
            "  operation        VARCHAR(50)," +
            "  measurement_type VARCHAR(50)," +
            "  changed_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP" +
            ")";

    private static final String DDL_IDX_OPERATION =
            "CREATE INDEX IF NOT EXISTS idx_qme_operation " +
            "ON quantity_measurement_entity (operation)";

    private static final String DDL_IDX_TYPE =
            "CREATE INDEX IF NOT EXISTS idx_qme_measurement_type " +
            "ON quantity_measurement_entity (measurement_type)";

    // ----------------------------------------------------------------
    private final ConnectionPool connectionPool;

    // ----------------------------------------------------------------
    // Constructor
    // ----------------------------------------------------------------
    public QuantityMeasurementDatabaseRepository() {
        this(ConnectionPool.getInstance());
    }

    /** Package-private constructor for testing with a custom pool. */
    QuantityMeasurementDatabaseRepository(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        logger.info("QuantityMeasurementDatabaseRepository initialised.");

        if (ApplicationConfig.getInstance().isSchemaAutoCreate()) {
            initSchema();
        }
    }

    // ----------------------------------------------------------------
    // IQuantityMeasurementRepository implementation
    // ----------------------------------------------------------------

    @Override
    public void save(QuantityMeasurementEntity entity) {
        Connection conn = connectionPool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT,
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setDouble(1, entity.resultValue);
            ps.setString(2, entity.operation);
            ps.setString(3, entity.measurementType);
            ps.setBoolean(4, entity.isError);
            ps.setString(5, entity.errorMessage);
            ps.setTimestamp(6, entity.createdAt != null
                    ? Timestamp.valueOf(entity.createdAt)
                    : Timestamp.valueOf(LocalDateTime.now()));

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        entity.id = keys.getLong(1);
                    }
                }
            }
            logger.debug("Entity saved to DB – id={}, operation={}", entity.id, entity.operation);

        } catch (SQLException e) {
            logger.error("Failed to save entity: {}", e.getMessage());
            throw new DatabaseException("Failed to save measurement entity.", e);
        } finally {
            connectionPool.releaseConnection(conn);
        }
    }

    @Override
    public List<QuantityMeasurementEntity> getAll() {
        return executeQuery(SQL_SELECT_ALL, ps -> { /* no params */ });
    }

    @Override
    public List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation) {
        return executeQuery(SQL_SELECT_BY_OPERATION, ps -> ps.setString(1, operation));
    }

    @Override
    public List<QuantityMeasurementEntity> getMeasurementsByType(String measurementType) {
        return executeQuery(SQL_SELECT_BY_TYPE, ps -> ps.setString(1, measurementType));
    }

    @Override
    public long getTotalCount() {
        Connection conn = connectionPool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_COUNT);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            logger.error("Failed to count entities: {}", e.getMessage());
            throw new DatabaseException("Failed to count measurement entities.", e);
        } finally {
            connectionPool.releaseConnection(conn);
        }
    }

    @Override
    public void deleteAll() {
        Connection conn = connectionPool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_ALL)) {
            int deleted = ps.executeUpdate();
            logger.info("Deleted {} measurement entities from DB.", deleted);
        } catch (SQLException e) {
            logger.error("Failed to delete all entities: {}", e.getMessage());
            throw new DatabaseException("Failed to delete all measurement entities.", e);
        } finally {
            connectionPool.releaseConnection(conn);
        }
    }

    @Override
    public String getPoolStatistics() {
        return connectionPool.getStatistics();
    }

    @Override
    public void releaseResources() {
        logger.info("Releasing database repository resources.");
        connectionPool.shutdown();
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    /** Functional interface for setting PreparedStatement parameters. */
    @FunctionalInterface
    private interface StatementPreparer {
        void prepare(PreparedStatement ps) throws SQLException;
    }

    private List<QuantityMeasurementEntity> executeQuery(
            String sql, StatementPreparer preparer) {

        List<QuantityMeasurementEntity> results = new ArrayList<>();
        Connection conn = connectionPool.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            preparer.prepare(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Query failed [{}]: {}", sql, e.getMessage());
            throw new DatabaseException("Failed to execute query.", e);
        } finally {
            connectionPool.releaseConnection(conn);
        }
        return results;
    }

    private QuantityMeasurementEntity mapRow(ResultSet rs) throws SQLException {
        QuantityMeasurementEntity entity;
        boolean isError = rs.getBoolean("is_error");
        if (isError) {
            entity = new QuantityMeasurementEntity(rs.getString("error_message"));
        } else {
            entity = new QuantityMeasurementEntity(
                    rs.getDouble("result_value"),
                    rs.getString("operation"),
                    rs.getString("measurement_type"));
        }
        entity.id = rs.getLong("id");
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            entity.createdAt = ts.toLocalDateTime();
        }
        return entity;
    }

    private void initSchema() {
        logger.info("Initialising database schema (auto-create).");
        Connection conn = connectionPool.getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(DDL_CREATE_MAIN_TABLE);
            stmt.execute(DDL_CREATE_HISTORY_TABLE);
            stmt.execute(DDL_IDX_OPERATION);
            stmt.execute(DDL_IDX_TYPE);
            logger.info("Database schema initialised successfully.");
        } catch (SQLException e) {
            logger.error("Schema initialisation failed: {}", e.getMessage());
            throw new DatabaseException("Failed to initialise database schema.", e);
        } finally {
            connectionPool.releaseConnection(conn);
        }
    }
}
