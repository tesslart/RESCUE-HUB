package rescuehub.service;

/** Нарушение бизнес-правила (например, попытка подтвердить уже решённую пару). Сообщение показывается пользователю. */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}
