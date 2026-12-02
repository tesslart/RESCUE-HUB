package rescuehub.repository;

/** Ошибка доступа к базе данных. Слой репозиториев не показывает диалогов — только бросает исключение. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
