package rescuehub.repository;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Фабрика соединений с файлом SQLite.
 * Для КАЖДОГО соединения включается PRAGMA foreign_keys = ON.
 */
public class SQLiteConnection {

    public static final String SCHEMA_RESOURCE = "/db/schema.sql";
    public static final String SEED_RESOURCE = "/db/seed.sql";

    private final Path databaseFile;
    private final String url;

    public SQLiteConnection(Path databaseFile) {
        this.databaseFile = databaseFile.toAbsolutePath();
        this.url = "jdbc:sqlite:" + this.databaseFile;
    }

    public Path databaseFile() {
        return databaseFile;
    }

    public Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
        return connection;
    }

    /** Создаёт таблицы, индексы и триггеры, если их ещё нет. */
    public void initSchema() {
        runScriptResource(SCHEMA_RESOURCE);
    }

    /** Загружает учебные данные из seed.sql одной транзакцией. */
    public void loadSeed() {
        runScriptResource(SEED_RESOURCE);
    }

    public boolean hasReports() {
        try (Connection c = open();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT EXISTS (SELECT 1 FROM reports)")) {
            return rs.next() && rs.getInt(1) == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось проверить наличие данных", e);
        }
    }

    private void runScriptResource(String resource) {
        String script = SqlScriptRunner.readResource(resource);
        try (Connection c = open()) {
            c.setAutoCommit(false);
            try {
                SqlScriptRunner.run(c, script);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка выполнения " + resource + ": " + e.getMessage(), e);
        }
    }
}
