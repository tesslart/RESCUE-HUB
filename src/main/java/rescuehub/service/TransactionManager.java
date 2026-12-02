package rescuehub.service;

import rescuehub.repository.DataAccessException;
import rescuehub.repository.SQLiteConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Выполняет работу сервиса через ОДНО соединение.
 * {@link #inTransaction} — commit при успехе, rollback при любой ошибке.
 */
public class TransactionManager {

    @FunctionalInterface
    public interface SqlWork<T> {
        T run(Connection connection) throws SQLException;
    }

    private final SQLiteConnection database;

    public TransactionManager(SQLiteConnection database) {
        this.database = database;
    }

    public <T> T inTransaction(SqlWork<T> work) {
        try (Connection c = database.open()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (Throwable t) {
                try {
                    c.rollback();
                } catch (SQLException rollbackError) {
                    t.addSuppressed(rollbackError);
                }
                throw t;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка базы данных: " + e.getMessage(), e);
        }
    }

    /** Только чтение — без явной транзакции. */
    public <T> T read(SqlWork<T> work) {
        try (Connection c = database.open()) {
            return work.run(c);
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка чтения из базы данных: " + e.getMessage(), e);
        }
    }
}
