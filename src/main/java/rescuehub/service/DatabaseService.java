package rescuehub.service;

import rescuehub.repository.SQLiteConnection;

/** Подготовка базы: схема при запуске и загрузка учебных данных из seed.sql в пустую базу. */
public class DatabaseService {

    private final SQLiteConnection database;

    public DatabaseService(SQLiteConnection database) {
        this.database = database;
    }

    public void initSchema() {
        database.initSchema();
    }

    public boolean hasReports() {
        return database.hasReports();
    }

    /** Загружает seed.sql только если в базе ещё нет ни одного объявления. */
    public void loadDemoData() {
        if (database.hasReports()) {
            throw new ServiceException("В базе уже есть объявления — учебные данные загружаются только в пустую базу.");
        }
        database.loadSeed();
    }

    public String location() {
        return database.databaseFile().toString();
    }
}
